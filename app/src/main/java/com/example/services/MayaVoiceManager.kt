package com.example.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice as AndroidTtsVoice
import android.util.Log
import com.example.ai.stripEmojisAndHearts
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice as GeminiVoice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale

private const val TAG = "MayaVoiceManager"
private const val PRIMARY_TTS_MODEL = "gemini-3.8-flash-lite-tts"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-tts"
private const val DEFAULT_SAMPLE_RATE = 24000
private val SAMPLE_RATE_REGEX = Regex("rate=(\\d+)")

/**
 * Shared girlfriend-voice engine used by both MainActivity and MayaBackgroundService.
 * Uses Firebase AI Logic Gemini neural TTS (gemini-3.8-flash-lite-tts -> gemini-3.8-flash-tts)
 * for warm, expressive human female speech, with tuned local female Android TTS as offline fallback.
 */
object MayaVoiceManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeSpeakJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null

    private var tts: TextToSpeech? = null
    @Volatile
    private var localReady = false
    private var currentPitch = 1.16f
    private var currentRate = 0.98f

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    fun init(context: Context) {
        if (tts != null) return
        val appContext = context.applicationContext
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                localReady = true
                selectBestSweetLocalVoice(tts)
                applyTone(currentPitch, currentRate)
                Log.d(TAG, "Local fallback TTS ready")
            } else {
                Log.w(TAG, "Local TTS init failed status=$status")
            }
        }
    }

    fun applyTone(pitch: Float, rate: Float) {
        currentPitch = pitch.coerceIn(0.85f, 1.45f)
        currentRate = rate.coerceIn(0.75f, 1.35f)
        tts?.setPitch(currentPitch)
        tts?.setSpeechRate(currentRate)
    }

    fun speak(
        context: Context,
        rawText: String,
        useAiVoice: Boolean = true,
        voiceName: String = "Aoede",
        pitch: Float = currentPitch,
        rate: Float = currentRate,
        onError: ((String) -> Unit)? = null
    ) {
        val clean = stripEmojisAndHearts(rawText)
        if (clean.isBlank()) return
        if (tts == null) init(context)
        applyTone(pitch, rate)

        stopCurrentAudio()

        if (!useAiVoice) {
            speakLocal(clean)
            return
        }

        activeSpeakJob = scope.launch {
            _isSpeaking.value = true
            try {
                val played = streamAndPlayGeminiSpeech(clean, voiceName)
                if (!played) {
                    Log.w(TAG, "Gemini TTS returned empty audio; falling back to local voice")
                    onError?.invoke("HD voice abhi empty aayi, phone voice chal rahi hai.")
                    speakLocal(clean)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini girlfriend TTS failed; falling back to local female voice", e)
                onError?.invoke("HD voice slow/offline hai, phone ki meethi voice chal rahi hai.")
                speakLocal(clean)
            } finally {
                _isSpeaking.value = false
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun streamAndPlayGeminiSpeech(text: String, voiceName: String): Boolean =
        withContext(Dispatchers.IO) {
            val models = listOf(PRIMARY_TTS_MODEL, FALLBACK_TTS_MODEL)
            var lastError: Exception? = null
            for (modelName in models) {
                var track: AudioTrack? = null
                var wroteAny = false
                try {
                    val model = Firebase.ai.generativeModel(
                        modelName = modelName,
                        generationConfig = generationConfig {
                            responseModalities = listOf(ResponseModality.AUDIO)
                            speechConfig = SpeechConfig(
                                voice = GeminiVoice(voiceName = voiceName),
                                languageCode = "hi-IN"
                            )
                        }
                    )
                    withTimeout(10_000L) {
                        model.generateContentStream(text).collect { chunk ->
                            val parts = chunk.candidates
                                .firstOrNull()
                                ?.content
                                ?.parts
                                ?.filterIsInstance<InlineDataPart>()
                                .orEmpty()
                            for (part in parts) {
                                val raw = part.inlineData
                                if (raw.isEmpty()) continue
                                val isWav = !wroteAny && raw.size > 44 &&
                                    raw[0] == 'R'.code.toByte() &&
                                    raw[1] == 'I'.code.toByte() &&
                                    raw[2] == 'F'.code.toByte() &&
                                    raw[3] == 'F'.code.toByte()
                                val pcm = if (isWav) raw.copyOfRange(44, raw.size) else raw
                                if (pcm.isEmpty()) continue

                                if (track == null) {
                                    val sr = parseSampleRate(part.mimeType)
                                    val minBuf = AudioTrack.getMinBufferSize(
                                        sr,
                                        AudioFormat.CHANNEL_OUT_MONO,
                                        AudioFormat.ENCODING_PCM_16BIT
                                    ).coerceAtLeast(4096)
                                    track = AudioTrack.Builder()
                                        .setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .build()
                                        )
                                        .setAudioFormat(
                                            AudioFormat.Builder()
                                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                                .setSampleRate(sr)
                                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                                .build()
                                        )
                                        .setBufferSizeInBytes(maxOf(minBuf, 32 * 1024))
                                        .setTransferMode(AudioTrack.MODE_STREAM)
                                        .build()
                                    activeAudioTrack = track
                                    track?.play()
                                }
                                if (activeAudioTrack === track) {
                                    track?.write(pcm, 0, pcm.size)
                                    wroteAny = true
                                }
                            }
                        }
                    }
                    if (wroteAny) {
                        track?.flush()
                        return@withContext true
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "TTS stream model $modelName failed", e)
                } finally {
                    track?.let { t ->
                        runCatching { t.stop() }
                        runCatching { t.release() }
                        if (activeAudioTrack === t) activeAudioTrack = null
                    }
                }
            }
            if (lastError != null) throw lastError
            false
        }

    private fun parseSampleRate(mimeType: String?): Int {
        if (mimeType.isNullOrBlank()) return DEFAULT_SAMPLE_RATE
        val match = SAMPLE_RATE_REGEX.find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(8000, 48000)
            ?: DEFAULT_SAMPLE_RATE
    }

    private fun speakLocal(clean: String) {
        if (localReady) {
            tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "maya_local_voice")
        }
    }

    fun stopCurrentAudio() {
        activeSpeakJob?.cancel()
        activeSpeakJob = null
        activeAudioTrack?.let { track ->
            activeAudioTrack = null
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.release() }
        }
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        stopCurrentAudio()
        tts?.shutdown()
        tts = null
        localReady = false
    }

    private fun selectBestSweetLocalVoice(engine: TextToSpeech?) {
        engine ?: return
        val hiLocale = Locale("hi", "IN")
        val enInLocale = Locale("en", "IN")
        val preferredTokens = listOf("hia", "hid", "hie", "f", "female", "woman", "sangeeta", "lekha", "aditi", "priya")
        val avoidTokens = listOf("male", "hib", "hic", "enc", "man", "rishi")

        val chosenVoice: AndroidTtsVoice? = runCatching {
            val voices = engine.voices.orEmpty()
            val hiVoices = voices.filter { it.locale.language.equals("hi", ignoreCase = true) }
            val enInVoices = voices.filter {
                it.locale.language.equals("en", ignoreCase = true) && it.locale.country.equals("IN", ignoreCase = true)
            }
            val pool = if (hiVoices.isNotEmpty()) hiVoices else enInVoices
            pool.sortedByDescending { voice ->
                val name = voice.name.lowercase()
                var score = 0
                if (preferredTokens.any { token -> name.contains(token) }) score += 50
                if (avoidTokens.any { token -> name.contains(token) }) score -= 40
                if (name.contains("local") || !voice.isNetworkConnectionRequired) score += 15
                if (voice.quality >= AndroidTtsVoice.QUALITY_HIGH) score += 20
                score
            }.firstOrNull()
        }.getOrNull()

        if (chosenVoice != null) {
            engine.setVoice(chosenVoice)
        } else {
            val res = engine.setLanguage(hiLocale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(enInLocale)
            }
        }
    }
}

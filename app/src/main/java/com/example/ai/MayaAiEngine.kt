package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AgentAction
import com.example.data.AiTurnResult
import com.example.data.AutoReplyMode
import com.example.data.ChatMessageEntity
import com.example.data.MayaPersona
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MayaAiEngine"
private const val PRIMARY_TIMEOUT_MS = 18_000L
private const val FALLBACK_TIMEOUT_MS = 28_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

// Defensively strip all emojis, pictographs, variation selectors, ZWJ, heart symbols, and text emoticons.
private val EMOJI_AND_HEART_REGEX = Regex(
    "[\\p{So}\\p{Cs}\\u200D\\uFE0F\\u2764\\u2665\\u2661\\u2763\\u2765\\u2766\\u2767\\u2600-\\u27BF]|</?3|:-?\\)|:-?D|;-?\\)|:-?P"
)
private val MULTI_SPACE_REGEX = Regex("[ \\t]{2,}")

fun stripEmojisAndHearts(text: String): String =
    text
        .replace(EMOJI_AND_HEART_REGEX, "")
        .replace(MULTI_SPACE_REGEX, " ")
        .trim()

private val PARTIAL_REPLY_REGEX = Regex("\"reply\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)")

class MayaAiEngine {

    private val agentTurnSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Short, fast Hinglish plain-text reply with NO emojis and NO hearts"),
            "actionType" to Schema.enumeration(
                values = listOf(
                    "NONE",
                    "OPEN_APP",
                    "PLAY_YOUTUBE",
                    "PLAY_MUSIC",
                    "MEDIA_NEXT",
                    "MEDIA_PREV",
                    "MEDIA_PLAY_PAUSE",
                    "VOLUME_UP",
                    "VOLUME_DOWN",
                    "SEND_WHATSAPP",
                    "CALL_CONTACT",
                    "SEND_SMS",
                    "TAP_TEXT",
                    "SWIPE_UP",
                    "SWIPE_DOWN",
                    "SKIP_AD",
                    "PRESS_BACK",
                    "PRESS_HOME",
                    "RUN_SCRIPT"
                ),
                description = "Phone automation action requested by user, or NONE for normal conversation"
            ),
            "target" to Schema.string(description = "App name, contact name, phone number, button label to click, or script name", nullable = true),
            "queryOrMessage" to Schema.string(description = "Video/song query or plain-text message body for WhatsApp/SMS without emojis", nullable = true),
            "actionLabel" to Schema.string(description = "Short plain-text Hinglish label of what Maya is doing", nullable = true),
            "memoryFact" to Schema.string(description = "Optional personal fact about the user worth remembering", nullable = true)
        ),
        optionalProperties = listOf("target", "queryOrMessage", "actionLabel", "memoryFact")
    )

    private fun createStructuredAgentModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = agentTurnSchema
                temperature = 0.65f
                maxOutputTokens = 512
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createTextModel(modelName: String, level: ThinkingLevel, maxTokens: Int = 1024): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    // Ultra-fast primary model for instant voice, chat, and auto-reply responses.
    private val fastPrimaryAgentModel by lazy {
        createStructuredAgentModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val fallbackAgentModel by lazy {
        createStructuredAgentModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fastPrimaryTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, maxTokens = 768)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, maxTokens = 1024)
    }

    private val visionPrimaryModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, maxTokens = 2048)
    }

    private val visionFallbackModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, maxTokens = 2048)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun chatAndPlan(
        userMessage: String,
        userName: String,
        persona: MayaPersona,
        memories: List<String>,
        recentHistory: List<ChatMessageEntity>,
        scriptNames: List<String>,
        autoRemember: Boolean,
        onPartialReply: ((String) -> Unit)? = null
    ): AiTurnResult {
        val memoryBlock = if (memories.isEmpty()) "None" else memories.take(4).joinToString(" | ")
        val scriptBlock = if (scriptNames.isEmpty()) "None" else scriptNames.joinToString(", ")
        val historyBlock = recentHistory.takeLast(4).joinToString("\n") {
            if (it.isUser) "U: ${it.text}" else "M: ${it.text}"
        }

        val prompt = """
${persona.systemTone}

User: $userName | Memory: $memoryBlock | Scripts: $scriptBlock
Recent:
$historyBlock
User: "$userMessage"

Rules:
- Reply FAST in 1 short natural Hinglish sentence.
- ZERO emojis, ZERO hearts, ZERO dil, ZERO <3 or :). Plain text only.
- If a phone action is requested (YouTube, music, skip ad, scroll, tap text, WhatsApp, call, SMS, open app, back/home, volume, next/prev, script), set actionType and fields.
- Fill memoryFact only if autoRemember=$autoRemember and a new personal fact was shared.
        """.trimIndent()

        val rawJson = runWithFallback(fastPrimaryAgentModel, fallbackAgentModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text.orEmpty()
                if (delta.isNotEmpty()) {
                    buffer.append(delta)
                    if (onPartialReply != null) {
                        val match = PARTIAL_REPLY_REGEX.find(buffer)
                        val partial = match?.groupValues?.getOrNull(1)
                            ?.replace("\\n", "\n")
                            ?.replace("\\\"", "\"")
                            ?.let(::stripEmojisAndHearts)
                        if (!partial.isNullOrBlank()) {
                            onPartialReply(partial)
                        }
                    }
                }
            }
            buffer.toString()
        }

        val json = JSONObject(rawJson)
        val reply = stripEmojisAndHearts(json.optString("reply", "Haan ji, main sun rahi hoon."))
            .ifBlank { "Haan ji, main sun rahi hoon." }
        val actionType = json.optString("actionType", "NONE")
        val target = json.optString("target", "").takeIf { it.isNotBlank() && it != "null" }?.let(::stripEmojisAndHearts)
        val queryOrMsg = json.optString("queryOrMessage", "").takeIf { it.isNotBlank() && it != "null" }?.let(::stripEmojisAndHearts)
        val actionLabel = json.optString("actionLabel", "").takeIf { it.isNotBlank() && it != "null" }?.let(::stripEmojisAndHearts)
        val memoryFact = json.optString("memoryFact", "").takeIf { it.isNotBlank() && it != "null" }?.let(::stripEmojisAndHearts)

        val action = when (actionType) {
            "OPEN_APP" -> if (target != null) AgentAction.OpenApp(target) else AgentAction.None
            "PLAY_YOUTUBE" -> AgentAction.PlayYouTube(queryOrMsg ?: target ?: "Trending Hindi songs")
            "PLAY_MUSIC" -> AgentAction.PlayMusic(queryOrMsg ?: target ?: "Romantic Hindi lo-fi")
            "MEDIA_NEXT" -> AgentAction.MediaControl("NEXT")
            "MEDIA_PREV" -> AgentAction.MediaControl("PREV")
            "MEDIA_PLAY_PAUSE" -> AgentAction.MediaControl("PLAY_PAUSE")
            "VOLUME_UP" -> AgentAction.MediaControl("VOLUME_UP")
            "VOLUME_DOWN" -> AgentAction.MediaControl("VOLUME_DOWN")
            "SEND_WHATSAPP" -> AgentAction.SendWhatsApp(
                recipientName = target ?: "",
                phone = target.orEmpty().filter { it.isDigit() || it == '+' },
                message = queryOrMsg ?: "Hey!"
            )
            "CALL_CONTACT" -> if (target != null) AgentAction.CallContact(target) else AgentAction.None
            "SEND_SMS" -> AgentAction.SendSms(
                phone = target.orEmpty().filter { it.isDigit() || it == '+' },
                message = queryOrMsg ?: "Hey!"
            )
            "TAP_TEXT" -> if (target != null) AgentAction.TapText(target) else AgentAction.None
            "SWIPE_UP" -> AgentAction.Swipe("UP")
            "SWIPE_DOWN" -> AgentAction.Swipe("DOWN")
            "SKIP_AD" -> AgentAction.SkipAd
            "PRESS_BACK" -> AgentAction.PressBack
            "PRESS_HOME" -> AgentAction.PressHome
            "RUN_SCRIPT" -> if (target != null) AgentAction.RunScript(target) else AgentAction.None
            else -> AgentAction.None
        }

        return AiTurnResult(
            replyText = reply,
            action = action,
            actionLabel = actionLabel,
            memorySuggestion = if (autoRemember) memoryFact else null
        )
    }

    suspend fun analyzeImageStream(
        bitmap: Bitmap,
        question: String,
        persona: MayaPersona,
        onChunk: (String) -> Unit
    ): String {
        val promptContent: Content = content {
            image(bitmap)
            text(
                "${persona.systemTone}\n\n" +
                    "User showed this image and asked: \"$question\". " +
                    "Answer concisely in plain-text Hinglish. NEVER use emojis or hearts. " +
                    "If it is a chat screenshot, suggest 2 short plain-text replies."
            )
        }
        return runWithFallback(visionPrimaryModel, visionFallbackModel) { model ->
            val acc = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    onChunk(stripEmojisAndHearts(acc.toString()))
                }
            }
            stripEmojisAndHearts(acc.toString())
        }
    }

    suspend fun generateAutoReply(
        sender: String,
        incomingMessage: String,
        mode: AutoReplyMode,
        persona: MayaPersona
    ): String {
        val styleNote = when (mode) {
            AutoReplyMode.GIRLFRIEND -> "Warm, natural Hinglish reply (1 short sentence, max 14 words)."
            AutoReplyMode.SMART_SHORT -> "Ultra-short polite Hinglish reply (max 8 words)."
            AutoReplyMode.BUSY -> "Polite Hinglish message saying the user is busy and will reply soon (max 12 words)."
        }
        val prompt = """
Generate ONLY the exact WhatsApp reply text.
STRICT: NO emojis, NO hearts, NO dil, NO quotes, NO labels. Plain text only.
Sender: $sender
Incoming: "$incomingMessage"
Style: $styleNote
Context: ${persona.title}
        """.trimIndent()

        return runWithFallback(fastPrimaryTextModel, fallbackTextModel) { model ->
            val acc = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                acc.append(chunk.text.orEmpty())
            }
            stripEmojisAndHearts(acc.toString().removeSurrounding("\""))
        }
    }

    suspend fun generateStudyOrJournalNote(
        mode: String,
        input: String,
        persona: MayaPersona,
        onChunk: (String) -> Unit
    ): String {
        val prompt = if (mode == "padhai") {
            "${persona.systemTone}\nExplain simply in concise plain-text Hinglish (3 short points, NO emojis, NO hearts):\n$input"
        } else {
            "${persona.systemTone}\nJournal entry:\n\"$input\"\nRespond with a warm 1-2 sentence plain-text Hinglish reflection. NO emojis, NO hearts."
        }
        return runWithFallback(fastPrimaryTextModel, fallbackTextModel) { model ->
            val acc = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    onChunk(stripEmojisAndHearts(acc.toString()))
                }
            }
            stripEmojisAndHearts(acc.toString())
        }
    }
}

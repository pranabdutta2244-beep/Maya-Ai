package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mayaDataStore: DataStore<Preferences> by preferencesDataStore(name = "maya_prefs")

enum class GirlfriendVoice(val voiceName: String, val label: String, val vibe: String) {
    AOEDE("Aoede", "Aoede", "Warm & Sweet"),
    KORE("Kore", "Kore", "Soft & Caring"),
    LEDA("Leda", "Leda", "Cute & Lively"),
    ZEPHYR("Zephyr", "Zephyr", "Bright & Gentle")
}

data class MayaUserPrefs(
    val userName: String = "dost",
    val persona: MayaPersona = MayaPersona.GIRLFRIEND,
    val onboardingDone: Boolean = false,
    val autoRemember: Boolean = true,
    val autoReplyEnabled: Boolean = false,
    val autoReplyMode: AutoReplyMode = AutoReplyMode.GIRLFRIEND,
    val ttsEnabled: Boolean = true,
    val aiVoiceEnabled: Boolean = true,
    val girlfriendVoice: GirlfriendVoice = GirlfriendVoice.AOEDE,
    val voicePitch: Float = 1.16f,
    val voiceRate: Float = 0.98f,
    val backgroundModeEnabled: Boolean = true,
    val selectedMoodIndex: Int = 0,
    val weatherCity: String = ""
)

class MayaPreferences(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val PERSONA = stringPreferencesKey("persona")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val AUTO_REMEMBER = booleanPreferencesKey("auto_remember")
        val AUTO_REPLY_ENABLED = booleanPreferencesKey("auto_reply_enabled")
        val AUTO_REPLY_MODE = stringPreferencesKey("auto_reply_mode")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val AI_VOICE_ENABLED = booleanPreferencesKey("ai_voice_enabled")
        val GIRLFRIEND_VOICE = stringPreferencesKey("girlfriend_voice")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val BACKGROUND_MODE = booleanPreferencesKey("background_mode_enabled")
        val MOOD_INDEX = intPreferencesKey("mood_index")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
    }

    val prefsFlow: Flow<MayaUserPrefs> = context.mayaDataStore.data.map { p ->
        val personaName = p[Keys.PERSONA] ?: MayaPersona.GIRLFRIEND.name
        val modeName = p[Keys.AUTO_REPLY_MODE] ?: AutoReplyMode.GIRLFRIEND.name
        val voiceKey = p[Keys.GIRLFRIEND_VOICE] ?: GirlfriendVoice.AOEDE.name
        MayaUserPrefs(
            userName = p[Keys.USER_NAME].orEmpty().ifBlank { "dost" },
            persona = runCatching { MayaPersona.valueOf(personaName) }.getOrDefault(MayaPersona.GIRLFRIEND),
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            autoRemember = p[Keys.AUTO_REMEMBER] ?: true,
            autoReplyEnabled = p[Keys.AUTO_REPLY_ENABLED] ?: false,
            autoReplyMode = runCatching { AutoReplyMode.valueOf(modeName) }.getOrDefault(AutoReplyMode.GIRLFRIEND),
            ttsEnabled = p[Keys.TTS_ENABLED] ?: true,
            aiVoiceEnabled = p[Keys.AI_VOICE_ENABLED] ?: true,
            girlfriendVoice = runCatching { GirlfriendVoice.valueOf(voiceKey) }.getOrDefault(GirlfriendVoice.AOEDE),
            voicePitch = (p[Keys.VOICE_PITCH] ?: 1.16f).coerceIn(0.85f, 1.45f),
            voiceRate = (p[Keys.VOICE_RATE] ?: 0.98f).coerceIn(0.75f, 1.35f),
            backgroundModeEnabled = p[Keys.BACKGROUND_MODE] ?: true,
            selectedMoodIndex = (p[Keys.MOOD_INDEX] ?: 0).coerceIn(0, DEFAULT_MOODS.lastIndex),
            weatherCity = p[Keys.WEATHER_CITY].orEmpty()
        )
    }

    suspend fun setUserName(name: String) {
        context.mayaDataStore.edit { it[Keys.USER_NAME] = name.trim().ifBlank { "dost" } }
    }

    suspend fun setPersona(persona: MayaPersona) {
        context.mayaDataStore.edit { it[Keys.PERSONA] = persona.name }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.mayaDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setAutoRemember(enabled: Boolean) {
        context.mayaDataStore.edit { it[Keys.AUTO_REMEMBER] = enabled }
    }

    suspend fun setAutoReplyEnabled(enabled: Boolean) {
        context.mayaDataStore.edit { it[Keys.AUTO_REPLY_ENABLED] = enabled }
    }

    suspend fun setAutoReplyMode(mode: AutoReplyMode) {
        context.mayaDataStore.edit { it[Keys.AUTO_REPLY_MODE] = mode.name }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.mayaDataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun setAiVoiceEnabled(enabled: Boolean) {
        context.mayaDataStore.edit { it[Keys.AI_VOICE_ENABLED] = enabled }
    }

    suspend fun setGirlfriendVoice(voice: GirlfriendVoice) {
        context.mayaDataStore.edit { it[Keys.GIRLFRIEND_VOICE] = voice.name }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.mayaDataStore.edit { it[Keys.VOICE_PITCH] = pitch.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setVoiceRate(rate: Float) {
        context.mayaDataStore.edit { it[Keys.VOICE_RATE] = rate.coerceIn(0.75f, 1.35f) }
    }

    suspend fun setBackgroundModeEnabled(enabled: Boolean) {
        context.mayaDataStore.edit { it[Keys.BACKGROUND_MODE] = enabled }
    }

    suspend fun setMoodIndex(index: Int) {
        context.mayaDataStore.edit { it[Keys.MOOD_INDEX] = index.coerceIn(0, DEFAULT_MOODS.lastIndex) }
    }

    suspend fun setWeatherCity(city: String) {
        context.mayaDataStore.edit { it[Keys.WEATHER_CITY] = city.trim() }
    }
}

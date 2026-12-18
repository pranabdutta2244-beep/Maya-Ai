package com.example.data

import androidx.compose.runtime.Immutable

enum class AppTab(val label: String) {
    HOME("Home"),
    SCAN("Scan"),
    YAADEIN("Yaadein"),
    CHAT("Chat")
}

enum class MayaPersona(val title: String, val subtitle: String, val systemTone: String) {
    GIRLFRIEND(
        title = "Girlfriend Mode",
        subtitle = "Warm, caring aur fast Hinglish dost (bina emoji ke)",
        systemTone = "You are Maya, a warm, caring AI companion who speaks natural Hinglish (Roman Hindi mixed with simple English). STRICT RULES: 1) Reply super fast and short (1 to 2 short sentences only unless asked for detail). 2) NEVER use any emojis, emoticons, hearts, dil, or special symbols. Plain text only. 3) Be respectful, friendly, and helpful."
    ),
    BESTIE(
        title = "Best Friend Mode",
        subtitle = "Fun, energetic yaar jo turant madad kare",
        systemTone = "You are Maya, a fast, helpful best friend and smart Android phone assistant speaking natural casual Hinglish. STRICT RULES: Reply in 1 to 2 crisp short sentences. NEVER use any emojis, emoticons, hearts, or special symbols. Plain text only."
    ),
    STUDY_BUDDY(
        title = "Padhai Buddy",
        subtitle = "Calm mentor jo simple steps me samjhaye",
        systemTone = "You are Maya, a calm, smart study partner speaking clear Hinglish. STRICT RULES: Keep replies concise and fast. NEVER use any emojis, emoticons, hearts, or special symbols. Plain text only."
    )
}

enum class AutoReplyMode(val title: String, val description: String) {
    GIRLFRIEND("Warm AI", "Sweet aur natural Hinglish reply"),
    SMART_SHORT("Short & Fast", "Seedha kaam ka 1-line reply"),
    BUSY("Busy Mode", "Batayegi ki tum abhi busy ho")
}

@Immutable
data class MoodOption(
    val label: String,
    val subtitle: String,
    val emoji: String
)

val DEFAULT_MOODS = listOf(
    MoodOption("Pyaar", "Sab badhiya", ""),
    MoodOption("Khush", "Mast vibe hai", ""),
    MoodOption("Shant", "Chill mode on", ""),
    MoodOption("Thaka", "Thoda aaram chahiye", ""),
    MoodOption("Josh", "Kaam karne ka mood", ""),
    MoodOption("Udaas", "Main hoon na", "")
)

@Immutable
data class ScriptStep(
    val type: String, // OPEN_APP, WAIT, TAP_TEXT, TAP_COORDS, SWIPE, TYPE_TEXT, SKIP_AD, PRESS_BACK, PRESS_HOME, PLAY_MEDIA
    val value: String = "",
    val x: Float = 0.5f, // normalized 0f..1f so touch scripts work across different screen sizes/phones!
    val y: Float = 0.5f,
    val delayMs: Long = 800L
) {
    fun displaySummary(): String = when (type) {
        "OPEN_APP" -> "App kholo: $value"
        "WAIT" -> "Wait ${delayMs}ms"
        "TAP_TEXT" -> "Tap \"$value\""
        "TAP_COORDS" -> "Tap (${(x * 100).toInt()}%, ${(y * 100).toInt()}%)"
        "SWIPE" -> "Swipe ${value.ifBlank { "UP" }}"
        "TYPE_TEXT" -> "Type \"$value\""
        "SKIP_AD" -> "Skip Ad dhoondo aur tap karo"
        "PRESS_BACK" -> "Back button dabao"
        "PRESS_HOME" -> "Home button dabao"
        "PLAY_MEDIA" -> "Video/Media Play karo"
        else -> "$type: $value"
    }
}

@Immutable
data class WeatherInfo(
    val temperatureC: Int,
    val condition: String,
    val humidityPercent: Int,
    val locationLabel: String
)

sealed interface AgentAction {
    data object None : AgentAction
    data class OpenApp(val appName: String, val packageName: String? = null) : AgentAction
    data class PlayYouTube(val query: String) : AgentAction
    data class PlayMusic(val query: String) : AgentAction
    data class MediaControl(val command: String) : AgentAction // PLAY_PAUSE, NEXT, PREV, VOLUME_UP, VOLUME_DOWN
    data class SendWhatsApp(val recipientName: String, val phone: String, val message: String) : AgentAction
    data class CallContact(val target: String) : AgentAction
    data class SendSms(val phone: String, val message: String) : AgentAction
    data class TapText(val targetText: String) : AgentAction
    data class TapCoords(val xNormalized: Float, val yNormalized: Float) : AgentAction
    data class Swipe(val direction: String) : AgentAction // UP, DOWN, LEFT, RIGHT
    data object SkipAd : AgentAction
    data object PressBack : AgentAction
    data object PressHome : AgentAction
    data class RunScript(val scriptName: String) : AgentAction
}

data class AiTurnResult(
    val replyText: String,
    val action: AgentAction = AgentAction.None,
    val actionLabel: String? = null,
    val memorySuggestion: String? = null
)

data class PermissionStatusSnapshot(
    val microphone: Boolean = false,
    val camera: Boolean = false,
    val phoneCalls: Boolean = false,
    val contacts: Boolean = false,
    val sms: Boolean = false,
    val location: Boolean = false,
    val phoneState: Boolean = false,
    val bluetooth: Boolean = false,
    val notifications: Boolean = false,
    val batteryUnrestricted: Boolean = false,
    val overlayAllowed: Boolean = false,
    val notificationListenerEnabled: Boolean = false,
    val accessibilityEnabled: Boolean = false
)

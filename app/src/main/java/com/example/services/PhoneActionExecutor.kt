package com.example.services

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.ContactsContract
import android.view.KeyEvent
import android.widget.Toast
import com.example.data.AgentAction
import com.example.data.ScriptStep
import java.net.URLEncoder

object PhoneActionExecutor {

    private val knownPackages = mapOf(
        "whatsapp" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "youtube" to "com.google.android.youtube",
        "gemini" to "com.google.android.apps.bard",
        "chatgpt" to "com.openai.chatgpt",
        "spotify" to "com.spotify.music"
    )

    fun executeAction(
        context: Context,
        action: AgentAction,
        findScriptByName: (String) -> List<ScriptStep>?,
        onStatus: (String) -> Unit
    ): String? {
        return when (action) {
            AgentAction.None -> null

            is AgentAction.OpenApp -> {
                val ok = openAppByName(context, action.appName, action.packageName)
                if (ok) "${action.appName} khol diya" else "${action.appName} is phone me nahi mila"
            }

            is AgentAction.PlayYouTube -> {
                playYouTubeSearch(context, action.query)
                "YouTube: ${action.query}"
            }

            is AgentAction.PlayMusic -> {
                playMusicSearch(context, action.query)
                "Music: ${action.query}"
            }

            is AgentAction.MediaControl -> {
                controlMedia(context, action.command)
                "Media: ${action.command.replace('_', ' ')}"
            }

            is AgentAction.SendWhatsApp -> {
                val resolvedPhone = if (action.phone.length >= 10) {
                    action.phone
                } else {
                    lookupContactPhone(context, action.recipientName).orEmpty()
                }
                sendWhatsAppMessage(context, resolvedPhone, action.message)
                "WhatsApp ready: ${action.recipientName.ifBlank { resolvedPhone }}"
            }

            is AgentAction.CallContact -> {
                val digits = action.target.filter { it.isDigit() || it == '+' }
                val phone = if (digits.length >= 7) digits else lookupContactPhone(context, action.target)
                if (!phone.isNullOrBlank()) {
                    dialNumber(context, phone)
                    "Calling ${action.target}"
                } else {
                    openDialer(context)
                    "Dialer khola (${action.target} number nahi mila)"
                }
            }

            is AgentAction.SendSms -> {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${action.phone}")).apply {
                    putExtra("sms_body", action.message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
                "SMS composer khola"
            }

            is AgentAction.TapText -> {
                val service = MayaAccessibilityService.instance
                if (service != null) {
                    val clicked = service.clickByText(action.targetText)
                    if (clicked) "Clicked: ${action.targetText}" else "\"${action.targetText}\" screen par nahi mila"
                } else {
                    "Accessibility ON karo tap karne ke liye"
                }
            }

            is AgentAction.TapCoords -> {
                val service = MayaAccessibilityService.instance
                if (service != null) {
                    service.tapNormalized(action.xNormalized, action.yNormalized)
                    "Tapped screen"
                } else {
                    "Accessibility ON karo touch ke liye"
                }
            }

            is AgentAction.Swipe -> {
                val service = MayaAccessibilityService.instance
                if (service != null) {
                    service.swipeDirection(action.direction)
                    "Swiped ${action.direction}"
                } else {
                    "Accessibility ON karo scroll ke liye"
                }
            }

            AgentAction.SkipAd -> {
                val service = MayaAccessibilityService.instance
                if (service != null) {
                    val ok = service.skipAd()
                    if (ok) "Skip Ad tap kar diya!" else "Skip button abhi screen par nahi dikha"
                } else {
                    "Accessibility ON karo Skip ke liye"
                }
            }

            AgentAction.PressBack -> {
                val service = MayaAccessibilityService.instance
                if (service != null && service.pressBackGlobal()) "Back pressed" else "Accessibility ON karo"
            }

            AgentAction.PressHome -> {
                val service = MayaAccessibilityService.instance
                if (service != null && service.pressHomeGlobal()) {
                    "Home pressed"
                } else {
                    val home = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(home) }
                    "Home khola"
                }
            }

            is AgentAction.RunScript -> {
                val steps = findScriptByName(action.scriptName)
                val service = MayaAccessibilityService.instance
                when {
                    steps.isNullOrEmpty() -> "Script '${action.scriptName}' nahi mila"
                    service == null -> "Pehle Accessibility Service ON karo (Setup Step 3)"
                    else -> {
                        service.runTouchScript(steps, onStatus)
                        "Running: ${action.scriptName}"
                    }
                }
            }
        }
    }

    fun openAppByName(context: Context, appName: String, explicitPackage: String? = null): Boolean {
        val pkg = explicitPackage ?: knownPackages[appName.trim().lowercase()]
        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(launch) }.onSuccess { return true }
            }
        }
        return false
    }

    fun playYouTubeSearch(context: Context, query: String) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val ytIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/results?search_query=$encoded")
        ).apply {
            setPackage("com.google.android.youtube")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(ytIntent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$encoded"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun playMusicSearch(context: Context, query: String) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val spotify = Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(spotify) }.onFailure {
            playYouTubeSearch(context, "$query song")
        }
    }

    fun sendWhatsAppMessage(context: Context, phoneDigits: String, message: String) {
        val cleanMessage = com.example.ai.stripEmojisAndHearts(message)
        val cleanPhone = phoneDigits.filter { it.isDigit() }
        val encodedMsg = URLEncoder.encode(cleanMessage, "UTF-8")
        val targetIntent = if (cleanPhone.length >= 10) {
            val finalPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
            Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$finalPhone&text=$encodedMsg"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanMessage)
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(targetIntent) }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanMessage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Message bhejo")) }
                .onFailure { Toast.makeText(context, "WhatsApp installed nahi hai", Toast.LENGTH_SHORT).show() }
        }
    }

    fun controlMedia(context: Context, command: String) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        when (command) {
            "VOLUME_UP" -> am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
            "VOLUME_DOWN" -> am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
            "PLAY_PAUSE" -> dispatchMediaKey(am, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            "NEXT" -> dispatchMediaKey(am, KeyEvent.KEYCODE_MEDIA_NEXT)
            "PREV" -> dispatchMediaKey(am, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    private fun dispatchMediaKey(am: AudioManager, keyCode: Int) {
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun dialNumber(context: Context, phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun openDialer(context: Context) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun lookupContactPhone(context: Context, queryName: String): String? {
        if (queryName.isBlank()) return null
        return runCatching {
            val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
            val args = arrayOf("%${queryName.trim()}%")
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                selection,
                args,
                null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }
}

package com.example.services

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.ai.MayaAiEngine
import com.example.data.MayaDatabase
import com.example.data.MayaPreferences
import com.example.data.MayaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "MayaNotifListener"

class MayaNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val aiEngine = MayaAiEngine()
    private val lastReplied = mutableMapOf<String, Long>()

    private val supportedPackages = mapOf(
        "com.whatsapp" to "WhatsApp",
        "com.whatsapp.w4b" to "WhatsApp Business",
        "com.google.android.apps.messaging" to "SMS",
        "com.samsung.android.messaging" to "SMS"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val notification = sbn?.notification ?: return
        val appLabel = supportedPackages[sbn.packageName] ?: return
        if (sbn.isOngoing) return

        val extras = notification.extras ?: return
        val sender = extras.getString(Notification.EXTRA_TITLE)?.trim().orEmpty()
        val messageText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (sender.isBlank() || messageText.isBlank()) return
        if (sender.equals("WhatsApp", ignoreCase = true) || messageText.contains("new messages", ignoreCase = true)) {
            return
        }

        // Cooldown prevents infinite reply loops on the same sender.
        val key = "${sbn.packageName}:$sender"
        val now = System.currentTimeMillis()
        if ((now - (lastReplied[key] ?: 0L)) < 15_000L) return

        scope.launch {
            try {
                val prefs = MayaPreferences(applicationContext).prefsFlow.first()
                val repo = MayaRepository(MayaDatabase.getInstance(applicationContext))

                if (!prefs.autoReplyEnabled) {
                    repo.logAutoReply(
                        appName = appLabel,
                        sender = sender,
                        incomingText = messageText,
                        replySent = "Auto-reply band hai — tap karke reply bhejo",
                        status = "LOGGED"
                    )
                    return@launch
                }

                // 1. Check user keyword rules first
                val rules = repo.getEnabledRules()
                val matchedRule = rules.firstOrNull { rule ->
                    messageText.contains(rule.triggerKeyword, ignoreCase = true)
                }

                val replyText = matchedRule?.replyTemplate?.let {
                    com.example.ai.stripEmojisAndHearts(it)
                } ?: runCatching {
                    aiEngine.generateAutoReply(
                        sender = sender,
                        incomingMessage = messageText,
                        mode = prefs.autoReplyMode,
                        persona = prefs.persona
                    )
                }.getOrElse { e ->
                    Log.e(TAG, "AI auto-reply failed", e)
                    ""
                }

                if (replyText.isBlank()) {
                    repo.logAutoReply(appLabel, sender, messageText, "Reply generate nahi ho paaya", "LOGGED")
                    return@launch
                }

                val sent = sendDirectReply(notification, replyText)
                if (sent) {
                    lastReplied[key] = now
                    repo.logAutoReply(appLabel, sender, messageText, replyText, "SENT")
                    if (prefs.ttsEnabled && prefs.backgroundModeEnabled) {
                        MayaVoiceManager.speak(
                            context = applicationContext,
                            rawText = "$sender ka message aaya tha, maine reply bhej diya: $replyText",
                            useAiVoice = prefs.aiVoiceEnabled,
                            voiceName = prefs.girlfriendVoice.voiceName,
                            pitch = prefs.voicePitch,
                            rate = prefs.voiceRate
                        )
                    }
                } else {
                    repo.logAutoReply(appLabel, sender, messageText, replyText, "MANUAL_READY")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed handling incoming notification", e)
            }
        }
    }

    private fun sendDirectReply(notification: Notification, replyText: String): Boolean {
        val actions = notification.actions ?: return false
        for (action in actions) {
            val remoteInputs = action.remoteInputs ?: continue
            if (remoteInputs.isEmpty()) continue
            val intent = Intent()
            val bundle = Bundle()
            for (input in remoteInputs) {
                bundle.putCharSequence(input.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
            return try {
                action.actionIntent.send(applicationContext, 0, intent)
                true
            } catch (e: Exception) {
                Log.e(TAG, "RemoteInput send failed", e)
                false
            }
        }
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}

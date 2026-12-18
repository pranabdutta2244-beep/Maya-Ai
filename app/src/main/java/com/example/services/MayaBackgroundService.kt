package com.example.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "MayaBgService"
private const val CHANNEL_ID = "maya_background_channel"
private const val NOTIFICATION_ID = 4107
const val ACTION_STOP_MAYA_BG = "com.example.action.STOP_MAYA_BACKGROUND"

class MayaBackgroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
        MayaVoiceManager.init(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_MAYA_BG) {
            stopSelfCleanly()
            return START_NOT_STICKY
        }

        val notification = buildPersistentNotification()
        try {
            startForeground(NOTIFICATION_ID, notification)
            _isRunning.value = true
            Log.d(TAG, "Maya background service started")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start foreground service", e)
            _isRunning.value = false
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        _isRunning.value = false
        Log.d(TAG, "Maya background service stopped")
    }

    private fun stopSelfCleanly() {
        _isRunning.value = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Maya Background Companion",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Maya ko background me active rakhta hai taaki wo sun aur reply kar sake."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildPersistentNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MayaBackgroundService::class.java).apply {
            action = ACTION_STOP_MAYA_BG
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Maya active hai")
            .setContentText("Background me chal rahi hai — auto-reply aur voice ready.")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPending)
            .addAction(0, "Band karo", stopPending)
            .build()
    }

    companion object {
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            runCatching {
                val intent = Intent(context, MayaBackgroundService::class.java)
                ContextCompat.startForegroundService(context, intent)
            }.onFailure { e ->
                Log.w(TAG, "Could not start MayaBackgroundService", e)
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, MayaBackgroundService::class.java))
            }
            _isRunning.value = false
        }
    }
}

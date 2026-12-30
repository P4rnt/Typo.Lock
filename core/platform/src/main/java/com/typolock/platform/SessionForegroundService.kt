package com.typolock.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Keeps the session alive with an ongoing notification (PLAN Phase 6).
 * The LockActivity owns the countdown and finalising; this service only
 * displays remaining time and stops itself when the session expires.
 * specialUse FGS type — declared in the manifest with its justification.
 */
class SessionForegroundService : Service() {

    private var tickJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val session = intent?.getParcelableExtra<ActiveSession>(EXTRA_SESSION)
        if (session == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, buildNotification(session), session)
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                delay(1_000)
                val remaining = session.endsAt - System.currentTimeMillis()
                if (remaining <= 0) {
                    stopSelf()
                    break
                }
                startForeground(NOTIFICATION_ID, buildNotification(session.copy()), session)
            }
        }
        return START_STICKY
    }

    private fun buildNotification(session: ActiveSession) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(com.typolock.platform.R.drawable.ic_notification)
        .setContentTitle("Focus session active")
        .setContentText("${session.modeName} · ${remainingLabel(session)} left")
        .setOngoing(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun remainingLabel(session: ActiveSession): String {
        val minutes = ((session.endsAt - System.currentTimeMillis()) / 60_000).coerceAtLeast(0)
        return minutes.toString()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Focus sessions", NotificationManager.IMPORTANCE_LOW),
                )
            }
        }
    }

    private fun startForeground(id: Int, notification: android.app.Notification, session: ActiveSession) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(id, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(id, notification)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        tickJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "typolock_session"
        private const val NOTIFICATION_ID = 1001
        private const val EXTRA_SESSION = "extra_active_session"

        fun start(context: Context, session: ActiveSession) {
            val intent = Intent(context, SessionForegroundService::class.java).apply {
                putExtra(EXTRA_SESSION, session)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SessionForegroundService::class.java))
        }
    }
}

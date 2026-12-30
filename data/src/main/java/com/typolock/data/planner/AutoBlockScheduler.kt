package com.typolock.data.planner

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.typolock.domain.planner.PlannerEvent
import java.util.concurrent.TimeUnit

/**
 * Auto-Block alarm scheduling (PLAN S12): exact alarms via
 * [AlarmManager] when permitted, WorkManager OneTimeWork fallback
 * otherwise. A heads-up reminder fires 2 minutes before start.
 */
object AutoBlockScheduler {

    const val EXTRA_EVENT_ID = "planner_event_id"
    const val ACTION_START = "com.typolock.action.AUTOBLOCK_START"
    const val ACTION_REMIND = "com.typolock.action.AUTOBLOCK_REMIND"

    private const val CHANNEL_ID = "planner_auto_block"
    private const val REMINDER_LEAD_MS = 2 * 60_000L

    /** Application context for PendingIntent creation; bound once at startup. */
    @Volatile
    private var appContext: Context? = null

    fun bind(context: Context) {
        appContext = context.applicationContext
    }

    /** Schedule (or reschedule) both the start alarm and the 2-min reminder. */
    fun schedule(context: Context, event: PlannerEvent) {
        val now = System.currentTimeMillis()
        if (event.startAt <= now) {
            cancel(context, event.id)
            return
        }
        ensureChannel(context)
        scheduleOne(context, event.id, event.startAt, ACTION_START)
        val reminderAt = event.startAt - REMINDER_LEAD_MS
        if (reminderAt > now) {
            scheduleOne(context, event.id, reminderAt, ACTION_REMIND)
        }
    }

    fun cancel(context: Context, eventId: Long) {
        cancelOne(context, eventId, ACTION_START)
        cancelOne(context, eventId, ACTION_REMIND)
        WorkManager.getInstance(context).cancelUniqueWork(workName(eventId))
    }

    /** Schedule one instant: exact alarm when allowed, else WorkManager. */
    private fun scheduleOne(context: Context, eventId: Long, triggerAt: Long, action: String) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        // canScheduleExactAlarms() and setExactAndAllowWhileIdle() are newer
        // APIs. Older devices use setExact(), while newer devices may need the
        // WorkManager fallback when exact alarms are not allowed.
        val exactAllowed = manager != null &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms())
        if (exactAllowed && manager != null) {
            val pending = pendingIntent(eventId, action)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            } else {
                manager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } else {
            // Fallback: WorkManager fires within minutes of the trigger.
            val delay = (triggerAt - System.currentTimeMillis()).coerceAtLeast(0)
            val request = OneTimeWorkRequestBuilder<AutoBlockWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    Data.Builder()
                        .putLong(EXTRA_EVENT_ID, eventId)
                        .putString("action", action)
                        .build(),
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(workName(eventId), ExistingWorkPolicy.REPLACE, request)
        }
    }

    private fun cancelOne(context: Context, eventId: Long, action: String) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        manager?.cancel(pendingIntent(eventId, action))
        WorkManager.getInstance(context).cancelUniqueWork(workName(eventId))
    }

    private fun pendingIntent(eventId: Long, action: String): PendingIntent {
        val base = appContext ?: error("AutoBlockScheduler.bind() not called")
        // Distinct requestCodes per action so start + reminder don't collide.
        val requestCode = if (action == ACTION_START) eventId.toInt() else (eventId + 1_000_000).toInt()
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        return PendingIntent.getBroadcast(
            base,
            requestCode,
            Intent(action).putExtra(EXTRA_EVENT_ID, eventId),
            flags,
        )
    }

    private fun workName(eventId: Long) = "auto_block_$eventId"

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Auto-Block",
                        NotificationManager.IMPORTANCE_HIGH,
                    ),
                )
            }
        }
    }

    /** Heads-up "lock shuru hone wala hai" notification (PLAN S12). */
    fun notifyReminder(context: Context, event: PlannerEvent) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Lock shuru hone wala hai")
            .setContentText("${event.title} · 2 min mein Auto-Block chalega")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
    }

    private const val REMINDER_NOTIFICATION_ID = 77001
}

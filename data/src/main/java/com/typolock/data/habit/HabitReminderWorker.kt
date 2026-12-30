package com.typolock.data.habit

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.typolock.platform.R

/**
 * Posts the daily habit reminder notification. Tapping it opens the app.
 * Scheduled by [HabitReminderScheduler] as a 24h periodic work.
 */
class HabitReminderWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {

    override fun doWork(): Result {
        val habitId = inputData.getLong(KEY_HABIT_ID, 0L)
        val title = inputData.getString(KEY_TITLE) ?: return Result.failure()
        postNotification(habitId, title)
        return Result.success()
    }

    private fun postNotification(habitId: Long, title: String) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(CHANNEL_ID) == null
        ) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Habit reminders", NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val launch = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(applicationContext.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        val pending = PendingIntent.getActivity(
            applicationContext,
            habitId.toInt(),
            launch,
            flags,
        )
        manager.notify(
            (habitId + 5000).toInt(),
            NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("TYPO·LOCK")
                .setContentText("$title — abhi karo, chhoti si jeet.")
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build(),
        )
    }

    companion object {
        const val KEY_HABIT_ID = "habit_id"
        const val KEY_TITLE = "habit_title"
        private const val CHANNEL_ID = "habit_reminders"
    }
}

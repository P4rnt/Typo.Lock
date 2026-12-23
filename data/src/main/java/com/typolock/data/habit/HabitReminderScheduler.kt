package com.typolock.data.habit

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.typolock.domain.model.Habit
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Daily periodic reminder for one habit, keyed by habit id.
 * [Habit.reminderAt] stores a timestamp whose hour/minute are the
 * time-of-day; the first run is aligned to the next occurrence.
 */
object HabitReminderScheduler {

    fun schedule(context: Context, habit: Habit) {
        val reminderAt = habit.reminderAt ?: return
        val calendar = Calendar.getInstance().apply {
            timeInMillis = reminderAt
        }
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, calendar.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val initialDelay = next.timeInMillis - now.timeInMillis
        val request = PeriodicWorkRequestBuilder<HabitReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay.coerceAtLeast(1), TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putLong(HabitReminderWorker.KEY_HABIT_ID, habit.id)
                    .putString(HabitReminderWorker.KEY_TITLE, habit.title)
                    .build(),
            )
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(
                workName(habit.id),
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
    }

    fun cancel(context: Context, habitId: Long) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(workName(habitId))
    }

    private fun workName(habitId: Long) = "habit_reminder_$habitId"
}

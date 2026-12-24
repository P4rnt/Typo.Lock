package com.typolock.data.planner

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.typolock.data.session.AppServices

/**
 * WorkManager fallback for Auto-Block (PLAN S12): fires when exact
 * alarms are not permitted. Delegates to the same start/remind
 * handling as [AutoBlockReceiver].
 */
class AutoBlockWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {

    override fun doWork(): Result {
        val eventId = inputData.getLong(AutoBlockScheduler.EXTRA_EVENT_ID, -1L)
        if (eventId < 0) return Result.failure()
        val action = inputData.getString("action")
            ?: AutoBlockScheduler.ACTION_START
        val app = applicationContext as? AppServices ?: return Result.failure()
        AutoBlockHandler.handle(applicationContext, app, eventId, action)
        return Result.success()
    }
}

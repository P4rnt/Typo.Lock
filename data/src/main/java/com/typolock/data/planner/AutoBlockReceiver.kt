package com.typolock.data.planner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.typolock.data.session.AppServices

/**
 * Exact-alarm entry point for Auto-Block (PLAN S12). Declared in the
 * app manifest; forwards to [AutoBlockHandler]. goAsync is not needed
 * because the handler runs its own IO scope.
 */
class AutoBlockReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(AutoBlockScheduler.EXTRA_EVENT_ID, -1L)
        if (eventId < 0) return
        val action = intent.action ?: return
        val app = context.applicationContext as? AppServices ?: return
        AutoBlockHandler.handle(context, app, eventId, action)
    }
}

package com.typolock.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.typolock.platform.SessionForegroundService

/**
 * Phase 6: after a reboot, restart the ongoing notification for a
 * session that was still live (the AccessibilityService re-binds on
 * its own once the user has enabled it). Auto-Block alarm
 * rescheduling joins here in Phase 8.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? TypoLockApplication ?: return
        val session = app.sessionStore.load()
        if (session != null && session.endsAt > System.currentTimeMillis()) {
            Log.i(TAG, "Recovering live session ${session.sessionId} after reboot")
            SessionForegroundService.start(context, session)
        }
    }

    private companion object {
        const val TAG = "TypoLockBoot"
    }
}

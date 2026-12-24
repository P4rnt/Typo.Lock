package com.typolock.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.typolock.platform.SessionForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Phase 6: after a reboot, restart the ongoing notification for a
 * session that was still live (the AccessibilityService re-binds on
 * its own once the user has enabled it). Phase 8: also reschedule
 * all future Auto-Block alarms.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? TypoLockApplication ?: return
        val session = app.sessionStore.load()
        if (session != null && session.endsAt > System.currentTimeMillis()) {
            Log.i(TAG, "Recovering live session ${session.sessionId} after reboot")
            // Android 12+ (API 31+) restricts starting FGS from the background;
            // a denied restart must never crash boot handling — the Auto-Block
            // reschedule below has to run regardless.
            runCatching { SessionForegroundService.start(context, session) }
                .onFailure { Log.w(TAG, "Could not restart session FGS after reboot", it) }
        }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { app.plannerRepository.rescheduleAutoBlocks() }
        }
    }

    private companion object {
        const val TAG = "TypoLockBoot"
    }
}

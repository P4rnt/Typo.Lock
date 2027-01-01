package com.typolock.data.planner

import android.content.Context
import android.util.Log
import com.typolock.data.session.AppServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.typolock.platform.PermissionChecker

/**
 * Shared handling for Auto-Block alarm / WorkManager fires (PLAN S12).
 * REMIND posts the heads-up notification; START begins a real focus
 * session for the event's mode (consent = the S12 Auto-Block toggle).
 * A session already running is never replaced.
 */
object AutoBlockHandler {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun handle(context: Context, app: AppServices, eventId: Long, action: String) {
        scope.launch {
            val event = runCatching { app.plannerRepository.getById(eventId) }.getOrNull()
            if (event == null || !event.autoBlock) return@launch
            when (action) {
                AutoBlockScheduler.ACTION_REMIND -> {
                    AutoBlockScheduler.notifyReminder(context, event)
                }
                AutoBlockScheduler.ACTION_START -> {
                    // Grace: a start more than 15 min late is stale.
                    if (event.startAt < System.currentTimeMillis() - GRACE_MS) return@launch
                    startSession(context, app, event)
                }
            }
        }
    }

    private suspend fun startSession(context: Context, app: AppServices, event: com.typolock.domain.planner.PlannerEvent) {
        if (app.sessionManager.getActiveSession() != null) {
            Log.i(TAG, "Auto-Block skipped: session already running")
            return
        }
        val modes = app.focusRepository.observeModes().firstOrNull().orEmpty()
        val mode = modes.firstOrNull { it.id == event.modeId } ?: modes.firstOrNull()
        if (mode == null) {
            Log.w(TAG, "Auto-Block skipped: no focus modes")
            return
        }
        val allowlist = app.focusRepository.observeAllowlist(mode.id).firstOrNull().orEmpty()
        val blocklist = app.focusRepository.observeBlocklist(mode.id).firstOrNull().orEmpty()
        // Auto-Block must not claim blocking is on when the Accessibility
        // permission is missing — fall back to a plain timer session.
        val blockingEnabled = PermissionChecker.checkAll(context).hasBlockingPermissions
        app.sessionManager.startSession(
            modeId = mode.id,
            modeName = mode.name,
            durationMin = event.durationMin,
            strict = mode.strictDefault,
            allowlist = allowlist,
            blocklist = blocklist,
            blockingEnabled = blockingEnabled,
        )
        Log.i(TAG, "Auto-Block started session for '${event.title}' (${mode.name})")
    }

    private const val GRACE_MS = 15 * 60_000L
    private const val TAG = "TypoLockAutoBlock"
}

package com.typolock.platform

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Blocker engine (PLAN Phase 6). Watches TYPE_WINDOW_STATE_CHANGED only,
 * reads the foreground package name, and asks [BlockerPolicy] what to do.
 * It never reads window content — `canRetrieveWindowContent=false` in the
 * config, and nothing here touches event text or node trees.
 *
 * Debounce: the same package firing repeatedly (app switch flicker)
 * counts once per 800ms so distraction counts stay honest.
 */
class TypoLockAccessibilityService : AccessibilityService() {

    private lateinit var sessionStore: SessionStore
    private lateinit var passStore: OpenPassStore

    private var lastHandledPackage: String? = null
    private var lastHandledAt: Long = 0L

    override fun onCreate() {
        super.onCreate()
        sessionStore = SessionStore(this)
        passStore = OpenPassStore(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) return
        // Permission revocation must immediately disable blocking, even
        // when a planner/widget session is still active.
        if (!PermissionChecker.checkAll(this).hasBlockingPermissions) return

        val now = System.currentTimeMillis()
        if (packageName == lastHandledPackage && now - lastHandledAt < DEBOUNCE_MS) return
        lastHandledPackage = packageName
        lastHandledAt = now

        val session = sessionStore.load() ?: return
        if (now >= session.endsAt) {
            sessionStore.clear()
            // Session is over: also drop the ongoing notification so it
            // cannot outlive the lock. The Room record is finalised by
            // the FGS/LockActivity completion path.
            SessionForegroundService.stop(this)
            return
        }
        if (!session.blockingEnabled) return

        when (BlockerPolicy.decide(packageName, session, passStore.load(packageName), now, this.packageName)) {
            BlockDecision.Allow -> Unit
            BlockDecision.BlockStrict -> {
                sessionStore.incrementDistractionCount()
                launchLock(packageName, strict = true)
            }
            BlockDecision.PauseFriction -> {
                sessionStore.incrementDistractionCount()
                launchLock(packageName, strict = false)
            }
        }
    }

    override fun onInterrupt() {
        // System interrupted the service; nothing to clean up — the
        // session store keeps the lock state for the next event.
    }

    private fun launchLock(packageName: String, strict: Boolean) {
        val intent = Intent().setComponent(
            android.content.ComponentName(this.packageName, LockActivityClass),
        ).apply {
            putExtra(EXTRA_PACKAGE_NAME, packageName)
            putExtra(EXTRA_STRICT, strict)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_blocked_package"
        const val EXTRA_STRICT = "extra_strict"
        private const val DEBOUNCE_MS = 800L

        /** LockActivity is defined in :feature:blocker — resolved by name to avoid a module cycle. */
        private val LockActivityClass = "com.typolock.feature.blocker.LockActivity"
    }
}

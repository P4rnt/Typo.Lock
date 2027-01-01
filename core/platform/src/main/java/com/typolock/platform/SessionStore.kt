package com.typolock.platform

import android.content.Context
import android.content.SharedPreferences

/**
 * Crash-safe persistence for the active session. Synchronous commit on
 * writes: the AccessibilityService may be killed at any moment and the
 * lock state must survive it (PLAN Phase 6).
 */
class SessionStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(session: ActiveSession) {
        prefs.edit()
            .putLong(KEY_ID, session.sessionId)
            .putString(KEY_MODE_ID, session.modeId)
            .putString(KEY_MODE_NAME, session.modeName)
            .putInt(KEY_PLANNED, session.plannedMin)
            .putLong(KEY_STARTED, session.startedAt)
            .putLong(KEY_ENDS, session.endsAt)
            .putBoolean(KEY_STRICT, session.strict)
            .putString(KEY_ALLOWLIST, session.allowlist.joinToString(","))
            .putString(KEY_BLOCKLIST, session.blocklist.joinToString(","))
            .putInt(KEY_DISTRACTIONS, session.distractionCount)
            .putBoolean(KEY_PARACHUTE, session.parachuteUsed)
            .putBoolean(KEY_BLOCKING_ENABLED, session.blockingEnabled)
            .commit()
    }

    fun load(): ActiveSession? {
        if (!prefs.contains(KEY_ID)) return null
        return ActiveSession(
            sessionId = prefs.getLong(KEY_ID, 0L),
            modeId = prefs.getString(KEY_MODE_ID, "") ?: "",
            modeName = prefs.getString(KEY_MODE_NAME, "") ?: "",
            plannedMin = prefs.getInt(KEY_PLANNED, 45),
            startedAt = prefs.getLong(KEY_STARTED, 0L),
            endsAt = prefs.getLong(KEY_ENDS, 0L),
            strict = prefs.getBoolean(KEY_STRICT, false),
            allowlist = prefs.getString(KEY_ALLOWLIST, "")
                ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
            blocklist = prefs.getString(KEY_BLOCKLIST, "")
                ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
            distractionCount = prefs.getInt(KEY_DISTRACTIONS, 0),
            parachuteUsed = prefs.getBoolean(KEY_PARACHUTE, false),
            blockingEnabled = prefs.getBoolean(KEY_BLOCKING_ENABLED, true),
        )
    }

    /** Counts one blocked-app attempt; returns the updated session. */
    fun incrementDistractionCount(): ActiveSession? {
        val session = load() ?: return null
        val updated = session.copy(distractionCount = session.distractionCount + 1)
        save(updated)
        return updated
    }

    fun markParachuteUsed(): ActiveSession? {
        val session = load() ?: return null
        val updated = session.copy(parachuteUsed = true)
        save(updated)
        return updated
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    private companion object {
        const val PREFS = "typolock_active_session"
        const val KEY_ID = "session_id"
        const val KEY_MODE_ID = "mode_id"
        const val KEY_MODE_NAME = "mode_name"
        const val KEY_PLANNED = "planned_min"
        const val KEY_STARTED = "started_at"
        const val KEY_ENDS = "ends_at"
        const val KEY_STRICT = "strict"
        const val KEY_ALLOWLIST = "allowlist"
        const val KEY_BLOCKLIST = "blocklist"
        const val KEY_DISTRACTIONS = "distraction_count"
        const val KEY_PARACHUTE = "parachute_used"
        const val KEY_BLOCKING_ENABLED = "blocking_enabled"
    }
}

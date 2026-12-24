package com.typolock.platform

import android.content.Context

/**
 * Per-app "Open anyway" passes from Friction Pause — 5 minutes each.
 * An expired pass is deleted on read so stale entries never accumulate.
 */
class OpenPassStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(packageName: String, durationMs: Long = DEFAULT_DURATION_MS, now: Long = System.currentTimeMillis()) {
        prefs.edit().putLong(packageName, now + durationMs).apply()
    }

    fun load(packageName: String, now: Long = System.currentTimeMillis()): OpenPass? {
        val expiresAt = prefs.getLong(packageName, 0L)
        if (expiresAt == 0L || now >= expiresAt) {
            if (expiresAt != 0L) prefs.edit().remove(packageName).apply()
            return null
        }
        return OpenPass(packageName = packageName, expiresAt = expiresAt)
    }

    fun clear(packageName: String) {
        prefs.edit().remove(packageName).apply()
    }

    companion object {
        const val DEFAULT_DURATION_MS = 5 * 60_000L
        private const val PREFS = "typolock_open_passes"
    }
}

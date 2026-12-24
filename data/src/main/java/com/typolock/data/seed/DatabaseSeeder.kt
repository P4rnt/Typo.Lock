package com.typolock.data.seed

import com.typolock.database.dao.AllowlistDao
import com.typolock.database.dao.ModeDao
import com.typolock.database.entity.AllowlistItem
import com.typolock.database.entity.Mode

/**
 * First-run seed (Phase 3): built-in modes + default Suitcase apps.
 * Idempotent — does nothing once any mode exists, so re-runs are safe.
 * Package names are the well-known launcher packages; if a device lacks
 * one, the Suitcase sheet (Phase 5) simply never shows it.
 */
class DatabaseSeeder(
    private val modeDao: ModeDao,
    private val allowlistDao: AllowlistDao,
) {
    suspend fun seedIfNeeded(now: Long = System.currentTimeMillis()) {
        if (modeDao.getAll().isNotEmpty()) return

        val modes = listOf(
            Mode(id = "study", name = "Study", iconKey = "book-open", defaultDurationMin = 45, createdAt = now),
            Mode(id = "work", name = "Work", iconKey = "briefcase", defaultDurationMin = 60, createdAt = now),
            Mode(id = "sleep", name = "Sleep", iconKey = "moon", defaultDurationMin = 60, createdAt = now),
        )
        modeDao.insertAll(modes)

        val alwaysAllowed = listOf(
            AllowlistItem(packageName = "com.google.android.dialer", label = "Phone", modeId = "study"),
            AllowlistItem(packageName = "com.android.dialer", label = "Phone", modeId = "study"),
            AllowlistItem(packageName = "com.google.android.apps.maps", label = "Maps", modeId = "study"),
            AllowlistItem(packageName = "com.typolock.app", label = "TYPO·LOCK", modeId = "study"),
            AllowlistItem(packageName = "com.spotify.music", label = "Spotify", modeId = "study"),
            AllowlistItem(packageName = "com.phonepe.app", label = "UPI / PhonePe", modeId = "study"),
        )
        allowlistDao.insertAll(alwaysAllowed)
    }
}

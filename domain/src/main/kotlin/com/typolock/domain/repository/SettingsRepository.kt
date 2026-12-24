package com.typolock.domain.repository

import com.typolock.domain.model.Settings
import kotlinx.coroutines.flow.Flow

/** DataStore-backed settings. Implementation lives in :data (Phase 3). */
interface SettingsRepository {
    val settings: Flow<Settings>

    /** Atomic read-modify-write against the current stored value. */
    suspend fun update(transform: (Settings) -> Settings)

    /** Clears every stored preference (Settings → Delete everything). */
    suspend fun resetAll()
}

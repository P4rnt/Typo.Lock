package com.typolock.domain.repository

import com.typolock.domain.model.AppEntry
import com.typolock.domain.model.FocusMode
import kotlinx.coroutines.flow.Flow

/**
 * Focus data: modes, per-mode allowlist (Suitcase) and blocklist.
 * Implementation in :data (Phase 5). Allowlist is capped at
 * [MAX_ALLOWLIST] entries — enforced here and again in the UI.
 */
interface FocusRepository {
    companion object {
        const val MAX_ALLOWLIST = 5
    }

    fun observeModes(): Flow<List<FocusMode>>

    suspend fun getMode(id: String): FocusMode?

    suspend fun createMode(mode: FocusMode): FocusMode

    suspend fun updateMode(mode: FocusMode)

    /** Built-in modes cannot be deleted; returns false if refused. */
    suspend fun deleteMode(id: String): Boolean

    fun observeAllowlist(modeId: String): Flow<List<AppEntry>>

    /** Replaces the mode's whole allowlist. Throws if over the cap. */
    suspend fun setAllowlist(modeId: String, entries: List<AppEntry>)

    fun observeBlocklist(modeId: String): Flow<List<AppEntry>>

    /** Replaces the mode's whole blocklist (no cap). */
    suspend fun setBlocklist(modeId: String, entries: List<AppEntry>)

    /** All launcher apps on the device, sorted by label. */
    suspend fun getInstalledApps(): List<AppEntry>
}

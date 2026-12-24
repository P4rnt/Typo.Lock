package com.typolock.domain.repository

import com.typolock.domain.profile.ProfileStats
import com.typolock.domain.profile.TowerFloor
import kotlinx.coroutines.flow.Flow

/** Profile/tower data (Phase 10). Implementation lives in :data. */
interface ProfileRepository {

    /** Live identity + stats for S15 (floors, level, hours, parachutes, streak). */
    fun observeStats(): Flow<ProfileStats>

    /** Tower floors oldest → newest. */
    fun observeFloors(): Flow<List<TowerFloor>>

    /** Full JSON backup of all app data (Settings → Export all data). */
    suspend fun exportJson(): String

    /** Wipes every table (incl. the FTS index), reseeds defaults, resets settings. */
    suspend fun deleteEverything()
}

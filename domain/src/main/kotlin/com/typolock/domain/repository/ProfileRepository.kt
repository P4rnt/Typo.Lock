package com.typolock.domain.repository

import com.typolock.domain.export.ImportResult
import com.typolock.domain.profile.InsightsCalculator
import com.typolock.domain.profile.ProfileStats
import com.typolock.domain.profile.TowerFloor
import kotlinx.coroutines.flow.Flow

/** Profile/tower data (Phase 10). Implementation lives in :data. */
interface ProfileRepository {

    /** Live identity + stats for S15 (floors, level, hours, parachutes, streak). */
    fun observeStats(): Flow<ProfileStats>

    /** Tower floors oldest → newest. */
    fun observeFloors(): Flow<List<TowerFloor>>

    /** One-shot insights snapshot (Phase 14): 7/28-day focus math. */
    suspend fun insights(): InsightsCalculator.Insights

    /**
     * Restore a JSON backup (Phase 14). REPLACES all current data
     * (transactional, like the exporter): caller must confirm first.
     * Rebuilds the notes FTS index and reschedules Auto-Blocks.
     */
    suspend fun importJson(jsonText: String): ImportResult

    /** Full JSON backup of all app data (Settings → Export all data). */
    suspend fun exportJson(): String

    /** Wipes every table (incl. the FTS index), reseeds defaults, resets settings. */
    suspend fun deleteEverything()
}

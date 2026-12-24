package com.typolock.domain.repository

import com.typolock.domain.planner.PlannerEvent
import kotlinx.coroutines.flow.Flow

/**
 * Planner data: time blocks + Auto-Block scheduling (Phase 8).
 * Implementation in :data. Saving an Auto-Block event is also the
 * consent record (PLAN S12: the toggle is the consent).
 */
interface PlannerRepository {

    fun observeInRange(start: Long, end: Long): Flow<List<PlannerEvent>>

    suspend fun getInRange(start: Long, end: Long): List<PlannerEvent>

    suspend fun getAll(): List<PlannerEvent>

    suspend fun getById(id: Long): PlannerEvent?

    /** Insert or update; returns the persisted event (with generated id). */
    suspend fun save(event: PlannerEvent): PlannerEvent

    suspend fun delete(id: Long)

    /**
     * (Re)schedule alarms for every future Auto-Block event, and cancel
     * alarms for past ones. Called after save/delete and on boot.
     */
    suspend fun rescheduleAutoBlocks()
}

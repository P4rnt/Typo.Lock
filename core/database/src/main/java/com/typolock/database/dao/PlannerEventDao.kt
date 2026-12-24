package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.typolock.database.entity.PlannerEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: PlannerEvent): Long

    @Update
    suspend fun update(event: PlannerEvent)

    @Query("DELETE FROM planner_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM planner_events WHERE startAt < :end AND endAt > :start ORDER BY startAt ASC")
    fun observeInRange(start: Long, end: Long): Flow<List<PlannerEvent>>

    @Query("SELECT * FROM planner_events WHERE startAt < :end AND endAt > :start ORDER BY startAt ASC")
    suspend fun getInRange(start: Long, end: Long): List<PlannerEvent>

    @Query("SELECT * FROM planner_events ORDER BY startAt ASC")
    suspend fun getAll(): List<PlannerEvent>

    /** Auto-Block events starting within the next [windowMs] — alarm scheduling source. */
    @Query("SELECT * FROM planner_events WHERE autoBlock = 1 AND startAt BETWEEN :now AND :until ORDER BY startAt ASC")
    suspend fun getAutoBlockDue(now: Long, until: Long): List<PlannerEvent>

    @Query("DELETE FROM planner_events")
    suspend fun clearAll()

    @Query("SELECT * FROM planner_events WHERE endAt > :now ORDER BY startAt ASC LIMIT 1")
    suspend fun getNextUpcoming(now: Long): PlannerEvent?
}

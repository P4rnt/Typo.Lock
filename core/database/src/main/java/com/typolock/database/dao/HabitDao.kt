package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.typolock.database.entity.Habit
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(habit: Habit): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<Habit>)

    @Update
    suspend fun update(habit: Habit)

    @Query("SELECT * FROM habits WHERE archivedAt IS NULL ORDER BY sortOrder ASC, id ASC")
    fun observeActive(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE archivedAt IS NULL ORDER BY sortOrder ASC, id ASC")
    suspend fun getActive(): List<Habit>

    /** Every habit including archived ones — used by backup export. */
    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, id ASC")
    suspend fun getAll(): List<Habit>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): Habit?

    /** Habit auto-ticked when a session of this mode completes (S08). */
    @Query("SELECT * FROM habits WHERE linkedFocusMode = :modeId AND archivedAt IS NULL LIMIT 1")
    suspend fun getByLinkedMode(modeId: String): Habit?

    @Query("UPDATE habits SET archivedAt = :archivedAt WHERE id = :id")
    suspend fun archive(id: Long, archivedAt: Long)

    @Query("DELETE FROM habits")
    suspend fun clearAll()
}

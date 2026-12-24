package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.typolock.database.entity.HabitLog
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HabitLog): Long

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND localDate = :localDate LIMIT 1")
    suspend fun getForDate(habitId: Long, localDate: String): HabitLog?

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY localDate DESC")
    fun observeForHabit(habitId: Long): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE localDate BETWEEN :from AND :to ORDER BY localDate ASC")
    suspend fun getForRange(from: String, to: String): List<HabitLog>

    @Query("SELECT * FROM habit_logs ORDER BY localDate ASC, id ASC")
    suspend fun getAll(): List<HabitLog>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND localDate = :localDate LIMIT 1")
    fun observeForDate(habitId: Long, localDate: String): Flow<HabitLog?>

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND localDate = :localDate")
    suspend fun deleteForDate(habitId: Long, localDate: String)

    @Query("DELETE FROM habit_logs")
    suspend fun clearAll()
}

package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.typolock.database.entity.StreakFreeze

@Dao
interface StreakFreezeDao {
    @Insert
    suspend fun insert(freeze: StreakFreeze)

    @Query("SELECT missedDate FROM streak_freezes WHERE habitId = :habitId")
    suspend fun getFreezeDates(habitId: Long): List<String>

    @Query("SELECT COUNT(*) FROM streak_freezes WHERE habitId = :habitId AND weekStart = :weekStart")
    suspend fun countForWeek(habitId: Long, weekStart: String): Int

    @Query("DELETE FROM streak_freezes")
    suspend fun clearAll()
}

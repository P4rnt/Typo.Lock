package com.typolock.domain.repository

import com.typolock.domain.model.Habit
import com.typolock.domain.model.HabitLog
import kotlinx.coroutines.flow.Flow

/**
 * Habit + log data (Phase 7). Freezes are per habit, 1 per ISO week,
 * stored as missed dates the streak calculator treats as completed.
 */
interface HabitRepository {
    fun observeActiveHabits(): Flow<List<Habit>>

    suspend fun getHabit(id: Long): Habit?

    suspend fun createHabit(habit: Habit): Long

    suspend fun updateHabit(habit: Habit)

    suspend fun archiveHabit(id: Long)

    suspend fun deleteHabit(id: Long)

    fun observeLogsForHabit(habitId: Long): Flow<List<HabitLog>>

    suspend fun getLogsInRange(fromDate: String, toDate: String): List<HabitLog>

    /** Insert a completed log for today, or delete it if one exists. Returns the new state. */
    suspend fun toggleToday(habitId: Long, localDate: String, targetValue: Int): Boolean

    /** Set today's value explicitly (Count / Duration steppers). */
    suspend fun setTodayValue(habitId: Long, localDate: String, value: Int)

    suspend fun getTodayLog(habitId: Long, localDate: String): HabitLog?

    suspend fun getFreezeDates(habitId: Long): Set<String>

    suspend fun hasFreezeThisWeek(habitId: Long, weekStart: String): Boolean

    suspend fun insertFreeze(habitId: Long, missedDate: String, weekStart: String)
}

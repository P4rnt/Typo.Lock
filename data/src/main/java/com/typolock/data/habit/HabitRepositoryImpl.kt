package com.typolock.data.habit

import android.content.Context
import com.typolock.data.widget.WidgetUpdater
import com.typolock.database.TypoLockDatabase
import com.typolock.database.entity.Habit as HabitEntity
import com.typolock.database.entity.HabitLog as HabitLogEntity
import com.typolock.database.entity.StreakFreeze
import com.typolock.domain.model.Habit
import com.typolock.domain.model.HabitLog
import com.typolock.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed [HabitRepository]. */
class HabitRepositoryImpl(
    context: Context,
    private val database: TypoLockDatabase,
) : HabitRepository {

    private val appContext: Context = context.applicationContext

    override fun observeActiveHabits(): Flow<List<Habit>> =
        database.habitDao().observeActive().map { list -> list.map { it.toDomain() } }

    override suspend fun getHabit(id: Long): Habit? =
        database.habitDao().getById(id)?.toDomain()

    override suspend fun createHabit(habit: Habit): Long =
        database.habitDao().insert(habit.toEntity())

    override suspend fun updateHabit(habit: Habit) {
        database.habitDao().update(habit.toEntity())
    }

    override suspend fun archiveHabit(id: Long) {
        database.habitDao().archive(id, System.currentTimeMillis())
    }

    override suspend fun deleteHabit(id: Long) {
        database.habitDao().getById(id)?.let { database.habitDao().update(it.copy(archivedAt = System.currentTimeMillis())) }
    }

    override fun observeLogsForHabit(habitId: Long): Flow<List<HabitLog>> =
        database.habitLogDao().observeForHabit(habitId).map { list -> list.map { it.toDomain() } }

    override suspend fun getLogsInRange(fromDate: String, toDate: String): List<HabitLog> =
        database.habitLogDao().getForRange(fromDate, toDate).map { it.toDomain() }

    override suspend fun toggleToday(habitId: Long, localDate: String, targetValue: Int): Boolean {
        val existing = database.habitLogDao().getForDate(habitId, localDate)
        return if (existing != null) {
            database.habitLogDao().deleteForDate(habitId, localDate)
            false
        } else {
            database.habitLogDao().insert(
                HabitLogEntity(
                    habitId = habitId,
                    localDate = localDate,
                    value = targetValue,
                    source = HabitLogEntity.SOURCE_MANUAL,
                    completedAt = System.currentTimeMillis(),
                ),
            )
            true
        }
        WidgetUpdater.updateHabitWidgets(appContext)
    }

    override suspend fun setTodayValue(habitId: Long, localDate: String, value: Int) {
        val existing = database.habitLogDao().getForDate(habitId, localDate)
        if (existing != null) {
            database.habitLogDao().deleteForDate(habitId, localDate)
        }
        if (value > 0) {
            database.habitLogDao().insert(
                HabitLogEntity(
                    habitId = habitId,
                    localDate = localDate,
                    value = value,
                    source = HabitLogEntity.SOURCE_MANUAL,
                    completedAt = System.currentTimeMillis(),
                ),
            )
        }
        WidgetUpdater.updateHabitWidgets(appContext)
    }

    override suspend fun getTodayLog(habitId: Long, localDate: String): HabitLog? =
        database.habitLogDao().getForDate(habitId, localDate)?.toDomain()

    override suspend fun getFreezeDates(habitId: Long): Set<String> =
        database.streakFreezeDao().getFreezeDates(habitId).toSet()

    override suspend fun hasFreezeThisWeek(habitId: Long, weekStart: String): Boolean =
        database.streakFreezeDao().countForWeek(habitId, weekStart) > 0

    override suspend fun insertFreeze(habitId: Long, missedDate: String, weekStart: String) {
        database.streakFreezeDao().insert(
            StreakFreeze(habitId = habitId, missedDate = missedDate, weekStart = weekStart),
        )
    }

    private fun HabitEntity.toDomain(): Habit = Habit(
        id = id, title = title, iconKey = iconKey, scheduleJson = scheduleJson,
        targetType = targetType, targetValue = targetValue, reminderAt = reminderAt,
        linkedFocusMode = linkedFocusMode, sortOrder = sortOrder, archivedAt = archivedAt,
    )

    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id, title = title, iconKey = iconKey, scheduleJson = scheduleJson,
        targetType = targetType, targetValue = targetValue, reminderAt = reminderAt,
        linkedFocusMode = linkedFocusMode, sortOrder = sortOrder, archivedAt = archivedAt,
    )

    private fun HabitLogEntity.toDomain(): HabitLog = HabitLog(
        id = id, habitId = habitId, localDate = localDate,
        value = value, source = source, completedAt = completedAt,
    )
}

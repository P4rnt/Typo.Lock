package com.typolock.feature.habits

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.platform.Haptics
import com.typolock.data.habit.HabitReminderScheduler
import com.typolock.domain.habit.StreakCalculator
import com.typolock.domain.model.Habit
import com.typolock.domain.model.HabitLog
import com.typolock.domain.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class HeatmapDay(
    val date: LocalDate,
    val level: Int,
    val count: Int,
)

data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val todayLogs: List<HabitLog> = emptyList(),
    val heatmap: List<HeatmapDay> = emptyList(),
    val completionPercent: Int = 0,
    val isLoading: Boolean = true,
    val selectedHabitId: Long? = null,
    /** Per-habit current streak (recomputed on every mutation). */
    val streaks: Map<Long, Int> = emptyMap(),
) {
    val scheduledToday: List<Habit>
        get() = habits.filter {
            StreakCalculator.isScheduledOn(it.scheduleJson, LocalDate.now())
        }
}

/**
 * Habits state (Phase 7, S09). Heatmap + completion are derived from
 * the log snapshot; streaks are computed per habit on demand by
 * [StreakCalculator] so they stay pure and testable.
 */
class HabitsViewModel(
    private val context: Context,
    private val habitRepository: HabitRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HabitsUiState())
    val state: StateFlow<HabitsUiState> = _state.asStateFlow()

    /** Last-84-days log snapshot, reloaded after every mutation. */
    private val logsState = MutableStateFlow<List<HabitLog>>(emptyList())

    init {
        viewModelScope.launch { loadLogs() }
        viewModelScope.launch {
            combine(
                habitRepository.observeActiveHabits(),
                logsState,
            ) { habits, logs ->
                HabitsUiState(
                    habits = habits,
                    todayLogs = logs.filter { it.localDate == LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) },
                    heatmap = buildHeatmap(logs, habits),
                    completionPercent = computeCompletion(habits, logs),
                    isLoading = false,
                    streaks = _state.value.streaks,
                )
            }.collect { _state.value = it }
        }
    }

    private suspend fun loadLogs() {
        logsState.value = habitRepository.getLogsInRange(
            LocalDate.now().minusDays(83).format(DateTimeFormatter.ISO_LOCAL_DATE),
            LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
        )
        loadStreaks()
    }

    private suspend fun loadStreaks() {
        val today = LocalDate.now()
        val streaks = mutableMapOf<Long, Int>()
        habitRepository.observeActiveHabits().firstOrNull()?.forEach { habit ->
            val logs = habitRepository.observeLogsForHabit(habit.id).firstOrNull().orEmpty()
            val completed = logs.mapNotNull { runCatching { LocalDate.parse(it.localDate) }.getOrNull() }.toSet()
            val frozen = habitRepository.getFreezeDates(habit.id)
                .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
            streaks[habit.id] = StreakCalculator.computeStreak(today, completed, frozen, habit.scheduleJson)
        }
        _state.update { it.copy(streaks = streaks) }
    }

    private fun buildHeatmap(logs: List<HabitLog>, habits: List<Habit>): List<HeatmapDay> {
        val byDate = logs.groupBy { LocalDate.parse(it.localDate) }
        val total = habits.size
        return (83 downTo 0).map { offset ->
            val date = LocalDate.now().minusDays(offset.toLong())
            val count = byDate[date]?.size ?: 0
            val level = when {
                count == 0 -> 0
                total > 0 && count >= total -> 3
                count >= 3 -> 2
                else -> 1
            }
            HeatmapDay(date = date, level = level, count = count)
        }
    }

    private fun computeCompletion(habits: List<Habit>, logs: List<HabitLog>): Int {
        val due = habits.filter {
            StreakCalculator.isScheduledOn(it.scheduleJson, LocalDate.now())
        }
        if (due.isEmpty()) return 0
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val done = due.count { habit ->
            logs.any { it.habitId == habit.id && it.localDate == today }
        }
        return (done * 100 / due.size).coerceIn(0, 100)
    }

    fun toggleToday(habit: Habit) {
        viewModelScope.launch {
            val checked = habitRepository.toggleToday(
                habitId = habit.id,
                localDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                targetValue = habit.targetValue,
            )
            // Phase 12: meaningful-moment haptic (confirm on check, tick on uncheck).
            if (checked) Haptics.confirm(context) else Haptics.tick(context, 10)
            loadLogs()
        }
    }

    fun setTodayValue(habit: Habit, value: Int) {
        viewModelScope.launch {
            habitRepository.setTodayValue(
                habitId = habit.id,
                localDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                value = value,
            )
            loadLogs()
        }
    }

    fun createHabit(habit: Habit) {
        viewModelScope.launch {
            val id = habitRepository.createHabit(habit)
            if (habit.reminderAt != null) {
                HabitReminderScheduler.schedule(context, habit.copy(id = id))
            }
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.updateHabit(habit)
            if (habit.reminderAt != null) {
                HabitReminderScheduler.schedule(context, habit)
            } else {
                HabitReminderScheduler.cancel(context, habit.id)
            }
        }
    }

    fun archiveHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.archiveHabit(id)
            HabitReminderScheduler.cancel(context, id)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.deleteHabit(id)
            HabitReminderScheduler.cancel(context, id)
        }
    }

    /** Reorder: persist new sortOrder for the whole list. */
    fun persistOrder(ordered: List<Habit>) {
        viewModelScope.launch {
            ordered.forEachIndexed { index, habit ->
                if (habit.sortOrder != index) {
                    habitRepository.updateHabit(habit.copy(sortOrder = index))
                }
            }
        }
    }

    /** Use the habit's weekly freeze on its most recent missed day. */
    suspend fun useFreeze(habit: Habit): Boolean {
        val today = LocalDate.now()
        val weekStart = StreakCalculator.weekStart(today).format(DateTimeFormatter.ISO_LOCAL_DATE)
        if (habitRepository.hasFreezeThisWeek(habit.id, weekStart)) return false
        val completed = habitRepository.observeLogsForHabit(habit.id).firstOrNull().orEmpty()
            .mapNotNull { runCatching { LocalDate.parse(it.localDate) }.getOrNull() }
            .toSet()
        val frozen = habitRepository.getFreezeDates(habit.id)
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
        val missed = StreakCalculator.latestMissedDay(today, completed, frozen, habit.scheduleJson)
            ?: return false
        habitRepository.insertFreeze(
            habitId = habit.id,
            missedDate = missed.format(DateTimeFormatter.ISO_LOCAL_DATE),
            weekStart = weekStart,
        )
        return true
    }

    fun selectHabit(id: Long?) {
        _state.update { it.copy(selectedHabitId = id) }
    }

    /** Last 30 days of logs for the detail screen's history list. */
    suspend fun getHistory(habitId: Long): List<HabitLog> =
        habitRepository.observeLogsForHabit(habitId).first()

    class Factory(
        private val context: Context,
        private val habitRepository: HabitRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HabitsViewModel::class.java))
            return HabitsViewModel(context, habitRepository) as T
        }
    }
}

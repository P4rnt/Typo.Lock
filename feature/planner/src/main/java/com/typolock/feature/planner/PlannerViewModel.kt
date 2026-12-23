package com.typolock.feature.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.domain.planner.OverlapValidator
import com.typolock.domain.planner.PlannerEvent
import com.typolock.domain.repository.PlannerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class PlannerViewMode { DAY, WEEK, MONTH }

data class PlannerUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val viewMode: PlannerViewMode = PlannerViewMode.DAY,
    val events: List<PlannerEvent> = emptyList(),
    val isLoading: Boolean = true,
    /** Draft being edited in the S12 sheet; null when closed. */
    val editingEvent: PlannerEvent? = null,
    val isCreating: Boolean = false,
    /** Overlap warning (D7): saving refused, first event wins. */
    val overlapWarning: String? = null,
    /** Suggestion titles from recent events (S12 smart suggestion). */
    val titleSuggestions: List<String> = emptyList(),
) {
    val eventsForSelectedDay: List<PlannerEvent>
        get() = events.filter { it.isOn(selectedDate) }

    val hasEventOn: (LocalDate) -> Boolean
        get() = { day -> events.any { it.isOn(day) } }
}

private fun PlannerEvent.isOn(day: LocalDate): Boolean {
    val zone = ZoneId.systemDefault()
    val startDay = java.time.Instant.ofEpochMilli(startAt).atZone(zone).toLocalDate()
    val endDay = java.time.Instant.ofEpochMilli(endAt).atZone(zone).toLocalDate()
    return day in startDay..endDay
}

/**
 * Planner state (Phase 8, S11/S12). The range observation follows
 * the selected view: one day, the week, or the month. Saves go
 * through [OverlapValidator] (D7) before the repository persists.
 */
class PlannerViewModel(
    private val plannerRepository: PlannerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PlannerUiState())
    val state: StateFlow<PlannerUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun selectDate(date: LocalDate) {
        _state.update { it.copy(selectedDate = date) }
        load()
    }

    fun setViewMode(mode: PlannerViewMode) {
        _state.update { it.copy(viewMode = mode) }
        load()
    }

    fun openCreate() {
        val day = _state.value.selectedDate
        _state.update {
            it.copy(
                isCreating = true,
                editingEvent = null,
                overlapWarning = null,
                titleSuggestions = suggestTitles(),
            )
        }
    }

    fun openEdit(event: PlannerEvent) {
        _state.update {
            it.copy(
                isCreating = false,
                editingEvent = event,
                overlapWarning = null,
                titleSuggestions = suggestTitles(),
            )
        }
    }

    fun closeSheet() {
        _state.update { it.copy(isCreating = false, editingEvent = null, overlapWarning = null) }
    }

    /**
     * Save a block. Auto-Block events that collide with an earlier
     * Auto-Block event are refused with a warning (D7); plain blocks
     * always save.
     */
    fun saveEvent(event: PlannerEvent) {
        viewModelScope.launch {
            val all = plannerRepository.getAll()
            val conflict = OverlapValidator.firstConflict(event, all)
            if (conflict != null) {
                _state.update {
                    it.copy(
                        overlapWarning = "Auto-Block '${conflict.title}' pehle se is time " +
                            "chalta hai. Pehle wala event priority rakhta hai.",
                    )
                }
                return@launch
            }
            plannerRepository.save(event)
            closeSheet()
            load()
        }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch {
            plannerRepository.delete(id)
            closeSheet()
            load()
        }
    }

    private fun load() {
        val current = _state.value
        val range = when (current.viewMode) {
            PlannerViewMode.DAY -> current.selectedDate to current.selectedDate.plusDays(1)
            PlannerViewMode.WEEK -> {
                val monday = current.selectedDate.minusDays(current.selectedDate.dayOfWeek.value - 1L)
                monday to monday.plusDays(7)
            }
            PlannerViewMode.MONTH -> {
                val first = current.selectedDate.withDayOfMonth(1)
                first to first.plusMonths(1)
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val zone = ZoneId.systemDefault()
            val from = range.first.atStartOfDay(zone).toInstant().toEpochMilli()
            val to = range.second.atStartOfDay(zone).toInstant().toEpochMilli()
            val events = plannerRepository.getInRange(from, to)
            _state.update { it.copy(events = events, isLoading = false) }
        }
    }

    private fun suggestTitles(): List<String> =
        _state.value.events
            .map { it.title }
            .distinct()
            .filter { it.isNotBlank() }
            .take(4)

    companion object {
        val MonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy")
        val DayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM")

        class Factory(
            private val plannerRepository: PlannerRepository,
        ) : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PlannerViewModel::class.java))
                return PlannerViewModel(plannerRepository) as T
            }
        }
    }
}

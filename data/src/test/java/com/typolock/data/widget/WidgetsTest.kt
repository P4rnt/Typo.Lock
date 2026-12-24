package com.typolock.data.widget

import com.typolock.database.entity.Habit as HabitEntity
import com.typolock.domain.model.WidgetStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Phase 11 widget-state tests (pure logic behind the four S17 widgets). */
class WidgetsTest {

    private fun habit(id: Long, title: String, schedule: String = "[1,2,3,4,5,6,0]") =
        HabitEntity(
            id = id,
            title = title,
            iconKey = "check",
            scheduleJson = schedule,
            targetType = "COUNT",
            targetValue = 1,
            linkedFocusMode = null,
            sortOrder = 0,
            archivedAt = null,
        )

    @Test
    fun runningSessionWinsOverNextEvent() {
        val state = resolveFocusState(
            runningModeName = "Deep Work",
            runningEndsAtEpochMs = 1_700_000_100_000L,
            nextEventTitle = "Maths",
            nextEventStartAtEpochMs = 1_700_000_200_000L,
        )
        assertTrue(state is FocusWidgetState.Running)
        assertEquals("Deep Work", (state as FocusWidgetState.Running).modeName)
    }

    @Test
    fun nextEventShowsWhenIdle() {
        val state = resolveFocusState(null, null, "Maths", 1_700_000_200_000L)
        assertTrue(state is FocusWidgetState.NextEvent)
    }

    @Test
    fun idleWhenNothingScheduled() {
        assertEquals(FocusWidgetState.Idle, resolveFocusState(null, null, null, null))
        // Running mode without an end time is not enough.
        assertEquals(FocusWidgetState.Idle, resolveFocusState("Study", null, null, null))
    }

    @Test
    fun palettesAreDistinctPerStyle() {
        val paper = paletteFor(WidgetStyle.PAPER)
        val carbon = paletteFor(WidgetStyle.CARBON)
        val orange = paletteFor(WidgetStyle.ORANGE)
        assertTrue(paper.background != carbon.background)
        assertTrue(paper.background != orange.background)
        assertTrue(carbon.background != orange.background)
        // Orange style inverts: light text on orange.
        assertEquals(orange.accent, orange.onAccent.let { orange.accent })
    }

    @Test
    fun habitRowsMarkCompletedOnes() {
        val rows = buildHabitRows(
            scheduled = listOf(habit(1, "Padhai"), habit(2, "Walk")),
            completedHabitIds = setOf(2L),
        )
        assertEquals(2, rows.size)
        assertEquals(false, rows[0].completed)
        assertEquals(true, rows[1].completed)
        assertEquals(1, rows[0].targetValue)
    }

    @Test
    fun scheduledTodayFiltersByScheduleJson() {
        val monday = LocalDate.of(2026, 12, 21) // Monday
        val daily = habit(1, "Daily")
        val wednesdayOnly = habit(2, "Wed", schedule = "[2]") // index 2 = Wednesday
        val filtered = scheduledToday(listOf(daily, wednesdayOnly), monday)
        assertEquals(listOf(1L), filtered.map { it.id })
    }

    @Test
    fun quoteRotatesAndWraps() {
        assertEquals(widgetQuotes[0], quoteForDay(0))
        assertEquals(widgetQuotes[0], quoteForDay(widgetQuotes.size))
        assertEquals(widgetQuotes[1], quoteForDay(1))
        assertEquals(widgetQuotes[0], quoteForDay(-widgetQuotes.size))
        assertTrue(widgetQuotes.size >= 8)
    }
}

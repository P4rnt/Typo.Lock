package com.typolock.domain.habit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Phase 7: streak rules — missed day, freeze, non-scheduled days, pending today. */
class StreakCalculatorTest {

    private val daily = "[0,1,2,3,4,5,6]"
    private val weekdays = "[0,1,2,3,4]"

    private fun dates(vararg iso: String): Set<LocalDate> = iso.map { LocalDate.parse(it) }.toSet()

    @Test
    fun countsConsecutiveDays() {
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                today, dates("2026-12-21", "2026-12-22", "2026-12-23"), emptySet(), daily,
            ),
        )
    }

    @Test
    fun pendingTodayDoesNotBreakStreak() {
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            2,
            StreakCalculator.computeStreak(
                today, dates("2026-12-21", "2026-12-22"), emptySet(), daily,
            ),
        )
    }

    @Test
    fun missedDayBreaksStreak() {
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            1,
            StreakCalculator.computeStreak(
                today, dates("2026-12-22", "2026-12-23"), emptySet(), daily,
            ),
        )
    }

    @Test
    fun freezeCoversMissedDay() {
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                today, dates("2026-12-21", "2026-12-23"), dates("2026-12-22"), daily,
            ),
        )
    }

    @Test
    fun nonScheduledDaysDoNotBreakWeekdayStreak() {
        // Dec 23 2026 is a Wednesday; Fri 18 + Mon 21 + Tue 22 + Wed 23.
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            4,
            StreakCalculator.computeStreak(
                today,
                dates("2026-12-18", "2026-12-21", "2026-12-22", "2026-12-23"),
                emptySet(),
                weekdays,
            ),
        )
    }

    @Test
    fun latestMissedDayFindsMostRecentGap() {
        val today = LocalDate.parse("2026-12-23")
        assertEquals(
            LocalDate.parse("2026-12-22"),
            StreakCalculator.latestMissedDay(
                today, dates("2026-12-21", "2026-12-23"), emptySet(), daily,
            ),
        )
        assertNull(
            StreakCalculator.latestMissedDay(
                today, dates("2026-12-21", "2026-12-22", "2026-12-23"), emptySet(), daily,
            ),
        )
    }

    @Test
    fun weekStartIsMonday() {
        assertEquals(LocalDate.parse("2026-12-21"), StreakCalculator.weekStart(LocalDate.parse("2026-12-23")))
        assertEquals(LocalDate.parse("2026-12-21"), StreakCalculator.weekStart(LocalDate.parse("2026-12-21")))
    }
}

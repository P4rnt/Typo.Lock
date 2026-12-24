package com.typolock.domain.habit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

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

    // ---- Phase 13 edge QA: timezone, DST, calendar boundaries ----

    @Test
    fun dstSpringForwardKeepsStreak() {
        // America/New_York springs forward on 2026-03-08 (2:00 -> 3:00).
        // Local dates still advance one day at a time — streak must not care.
        val zone = ZoneId.of("America/New_York")
        val today = Instant.parse("2026-03-09T15:00:00Z").atZone(zone).toLocalDate()
        assertEquals(
            4,
            StreakCalculator.computeStreak(
                today,
                dates("2026-03-06", "2026-03-07", "2026-03-08", "2026-03-09"),
                emptySet(),
                daily,
            ),
        )
    }

    @Test
    fun dstFallBackKeepsStreak() {
        // America/New_York falls back on 2026-11-01 (a 25-hour local day).
        val zone = ZoneId.of("America/New_York")
        val today = Instant.parse("2026-11-02T15:00:00Z").atZone(zone).toLocalDate()
        assertEquals(
            4,
            StreakCalculator.computeStreak(
                today,
                dates("2026-10-30", "2026-10-31", "2026-11-01", "2026-11-02"),
                emptySet(),
                daily,
            ),
        )
    }

    @Test
    fun sameInstantHasDifferentLocalDatesAcrossTimezones() {
        // 2026-01-01T02:00Z is already Jan 1 in Kiritimati (+14) but
        // still Dec 31 in Honolulu (-10). Repos always pass
        // LocalDate.now(ZoneId.systemDefault()), so the streak follows
        // the user's wall clock after travel or a timezone change.
        val instant = Instant.parse("2026-01-01T02:00:00Z")
        val kiritimati = instant.atZone(ZoneId.of("Pacific/Kiritimati")).toLocalDate()
        val honolulu = instant.atZone(ZoneId.of("Pacific/Honolulu")).toLocalDate()
        assertEquals(LocalDate.parse("2026-01-01"), kiritimati)
        assertEquals(LocalDate.parse("2025-12-31"), honolulu)
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                kiritimati,
                dates("2025-12-30", "2025-12-31", "2026-01-01"),
                emptySet(), daily,
            ),
        )
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                honolulu,
                dates("2025-12-29", "2025-12-30", "2025-12-31"),
                emptySet(), daily,
            ),
        )
    }

    @Test
    fun yearBoundaryAndLeapDayKeepStreak() {
        val newYear = LocalDate.parse("2026-01-01")
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                newYear,
                dates("2025-12-30", "2025-12-31", "2026-01-01"),
                emptySet(), daily,
            ),
        )
        val leap = LocalDate.parse("2028-03-01") // 2028 is a leap year
        assertEquals(
            3,
            StreakCalculator.computeStreak(
                leap,
                dates("2028-02-28", "2028-02-29", "2028-03-01"),
                emptySet(), daily,
            ),
        )
    }

    @Test
    fun weekStartIsMonday() {
        assertEquals(LocalDate.parse("2026-12-21"), StreakCalculator.weekStart(LocalDate.parse("2026-12-23")))
        assertEquals(LocalDate.parse("2026-12-21"), StreakCalculator.weekStart(LocalDate.parse("2026-12-21")))
    }
}

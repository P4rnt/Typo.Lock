package com.typolock.domain.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ProfileStatsTest {

    // ── Level thresholds (floors) ─────────────────────────────────────

    @Test
    fun levelUnlocksAtFloorThresholds() {
        assertEquals(Level.NOVICE, LevelCalculator.levelFor(0))
        assertEquals(Level.NOVICE, LevelCalculator.levelFor(9))
        assertEquals(Level.FOCUSED, LevelCalculator.levelFor(10))
        assertEquals(Level.FOCUSED, LevelCalculator.levelFor(24))
        assertEquals(Level.MONK, LevelCalculator.levelFor(25))
        assertEquals(Level.MONK, LevelCalculator.levelFor(49))
        assertEquals(Level.ZEN_MASTER, LevelCalculator.levelFor(50))
        assertEquals(Level.ZEN_MASTER, LevelCalculator.levelFor(500))
    }

    @Test
    fun floorsToNextCountsUpToNextThreshold() {
        assertEquals(10, LevelCalculator.floorsToNext(0))
        assertEquals(15, LevelCalculator.floorsToNext(10))
        assertEquals(1, LevelCalculator.floorsToNext(49))
        assertNull(LevelCalculator.floorsToNext(50))
        assertNull(LevelCalculator.floorsToNext(500))
    }

    @Test
    fun progressIsFractionWithinLevel() {
        assertEquals(0f, LevelCalculator.progressToNext(0), 0.001f)
        assertEquals(0.5f, LevelCalculator.progressToNext(5), 0.001f)
        assertEquals(0f, LevelCalculator.progressToNext(10), 0.001f)
        assertEquals(1f, LevelCalculator.progressToNext(50), 0.001f)
    }

    // ── Hours saved = completed minutes ───────────────────────────────

    @Test
    fun totalMinutesSumsCompletedSessions() {
        val sessions = listOf(
            SessionMinutes(endedAtEpochMs = 1, minutes = 25),
            SessionMinutes(endedAtEpochMs = 2, minutes = 45),
            SessionMinutes(endedAtEpochMs = 3, minutes = 0),
        )
        assertEquals(70, StatsCalculator.totalMinutes(sessions))
        assertEquals(0, StatsCalculator.totalMinutes(emptyList()))
    }

    @Test
    fun formatHoursRendersOneDecimal() {
        assertEquals("0.0", StatsCalculator.formatHours(0))
        assertEquals("0.8", StatsCalculator.formatHours(45))
        assertEquals("1.5", StatsCalculator.formatHours(90))
        assertEquals("12.5", StatsCalculator.formatHours(750))
    }

    @Test
    fun weeklyMinutesCountsOnlyCurrentWeek() {
        // 2026-12-23 is a Wednesday; week = Mon 21st … Sun 27th.
        val now = epochAt(LocalDate.of(2026, 12, 23))
        val sessions = listOf(
            SessionMinutes(epochAt(LocalDate.of(2026, 12, 21)), 30), // Mon — in
            SessionMinutes(epochAt(LocalDate.of(2026, 12, 27)), 20), // Sun — in
            SessionMinutes(epochAt(LocalDate.of(2026, 12, 20)), 99), // last Sun — out
            SessionMinutes(epochAt(LocalDate.of(2026, 12, 28)), 99), // next Mon — out
        )
        assertEquals(50, StatsCalculator.weeklyMinutes(sessions, now))
    }

    @Test
    fun parachutesUsedCountsOnlyCurrentMonth() {
        val now = epochAt(LocalDate.of(2026, 12, 23))
        val usedAt = listOf(
            epochAt(LocalDate.of(2026, 12, 1)),
            epochAt(LocalDate.of(2026, 12, 23)),
            epochAt(LocalDate.of(2026, 11, 30)), // last month — not counted
        )
        assertEquals(2, StatsCalculator.parachutesUsedThisMonth(usedAt, now))
    }

    @Test
    fun initialsFromName() {
        assertEquals("AS", StatsCalculator.initialsOf("Aarav Shah"))
        assertEquals("A", StatsCalculator.initialsOf("Aarav"))
        assertEquals("AS", StatsCalculator.initialsOf("  aarav   shah "))
        assertEquals("TL", StatsCalculator.initialsOf(""))
        assertEquals("TL", StatsCalculator.initialsOf("   "))
    }

    private fun epochAt(date: LocalDate): Long =
        date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

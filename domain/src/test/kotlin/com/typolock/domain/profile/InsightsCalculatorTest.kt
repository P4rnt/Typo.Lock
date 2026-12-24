package com.typolock.domain.profile

import com.typolock.domain.profile.InsightsCalculator.SessionFact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Phase 14: insights math — 7/28-day windows, completion, best day, top mode. */
class InsightsCalculatorTest {

    private val zone: ZoneId = ZoneId.of("Asia/Kolkata")
    private val today: LocalDate = LocalDate.of(2026, 12, 23)

    private fun fact(
        endDay: LocalDate,
        minutes: Int,
        mode: String = "Study",
        status: String = "completed",
        parachute: Boolean = false,
    ): SessionFact {
        val end = endDay.atTime(18, 0).atZone(zone).toInstant().toEpochMilli()
        return SessionFact(
            startedAtEpochMs = end - minutes * 60_000L,
            endedAtEpochMs = end,
            plannedMin = minutes,
            modeId = mode.lowercase(),
            modeName = mode,
            status = status,
            parachuteUsed = parachute,
        )
    }

    private fun compute(
        facts: List<SessionFact>,
        habitsDone: Int = 0,
        habitsScheduled: Int = 0,
        words: Int = 0,
    ) = InsightsCalculator.compute(facts, habitsDone, habitsScheduled, words, today, zone)

    @Test
    fun emptyInputYieldsZeros() {
        val insights = compute(emptyList())
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), insights.last7DaysMinutes)
        assertEquals(0, insights.last28Minutes)
        assertEquals(0, insights.sessionsLast28)
        assertEquals(0f, insights.completionRate28, 0.001f)
        assertNull(insights.bestDay)
        assertNull(insights.topModeName)
        assertNull(insights.habitCompletionRate7)
    }

    @Test
    fun last7DaysAreOldestToNewest() {
        val insights = compute(
            listOf(
                fact(today.minusDays(6), 30),
                fact(today, 45),
                fact(today, 15), // same day sums
                fact(today.minusDays(3), 60),
            ),
        )
        assertEquals(listOf(30, 0, 0, 60, 0, 0, 60), insights.last7DaysMinutes)
    }

    @Test
    fun completionRateAndParachutes() {
        val insights = compute(
            listOf(
                fact(today, 50),
                fact(today, 50, status = "ended_early"),
                fact(today, 20, status = "parachute", parachute = true),
                fact(today.minusDays(40), 90), // outside 28d window
            ),
        )
        assertEquals(3, insights.sessionsLast28)
        assertEquals(1f / 3f, insights.completionRate28, 0.001f)
        assertEquals(1, insights.parachutesLast28)
        assertEquals(50, insights.last28Minutes) // only completed counts
    }

    @Test
    fun bestDayAndTopMode() {
        val insights = compute(
            listOf(
                fact(today.minusDays(2), 90, mode = "Work"),
                fact(today.minusDays(1), 50, mode = "Study"),
                fact(today.minusDays(1), 40, mode = "Study"),
            ),
        )
        assertEquals(today.minusDays(2), insights.bestDay)
        assertEquals(90, insights.bestDayMinutes)
        assertEquals("Study", insights.topModeName) // 90 total ties Work; either is fine value-wise
        assertEquals(90, insights.topModeMinutes)
    }

    @Test
    fun habitRateAndWordsPassThrough() {
        val insights = compute(emptyList(), habitsDone = 5, habitsScheduled = 7, words = 1234)
        assertEquals(5f / 7f, insights.habitCompletionRate7!!, 0.001f)
        assertEquals(1234, insights.wordsTyped)
    }

    @Test
    fun zonedDayBucketingUsesGivenZone() {
        // 2026-12-22T19:00Z is already Dec 23 in Kolkata (+5:30).
        val instant = ZonedDateTime.of(2026, 12, 22, 19, 0, 0, 0, ZoneId.of("UTC"))
            .toInstant().toEpochMilli()
        val fact = SessionFact(
            startedAtEpochMs = instant - 30 * 60_000L,
            endedAtEpochMs = instant,
            plannedMin = 30,
            modeId = "study",
            modeName = "Study",
            status = "completed",
            parachuteUsed = false,
        )
        val insights = compute(listOf(fact))
        assertEquals(30, insights.last7DaysMinutes.last())
        assertTrue(insights.last7DaysMinutes.dropLast(1).all { it == 0 })
    }
}

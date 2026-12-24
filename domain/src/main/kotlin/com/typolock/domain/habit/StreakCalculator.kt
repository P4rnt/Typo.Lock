package com.typolock.domain.habit

import java.time.LocalDate

/**
 * Streak + schedule math (Phase 7). Pure and unit-tested.
 *
 * Rules (PLAN §5 / decision D6):
 *  - Week starts Monday (ISO).
 *  - Non-scheduled weekdays never break a streak.
 *  - A not-yet-done *today* never breaks a streak early.
 *  - A frozen missed day counts as completed (1 freeze per habit per week).
 */
object StreakCalculator {

    /** Parses "[0,1,2,3,4,5,6]" (0 = Monday … 6 = Sunday). */
    fun parseSchedule(scheduleJson: String): Set<Int> =
        scheduleJson.removeSurrounding("[", "]")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..6 }
            .toSet()

    fun isScheduledOn(scheduleJson: String, date: LocalDate): Boolean =
        (date.dayOfWeek.value - 1) in parseSchedule(scheduleJson)

    /** Monday of the ISO week containing [date]. */
    fun weekStart(date: LocalDate): LocalDate =
        date.minusDays((date.dayOfWeek.value - 1).toLong())

    /**
     * Consecutive scheduled days ending today (or yesterday if today is
     * still pending). Frozen days count as done.
     */
    fun computeStreak(
        today: LocalDate,
        completedDates: Set<LocalDate>,
        frozenDates: Set<LocalDate>,
        scheduleJson: String,
    ): Int {
        val scheduled = parseSchedule(scheduleJson)
        var streak = 0
        var cursor = today
        while (true) {
            if ((cursor.dayOfWeek.value - 1) !in scheduled) {
                cursor = cursor.minusDays(1)
                continue
            }
            if (cursor in completedDates || cursor in frozenDates) {
                streak++
                cursor = cursor.minusDays(1)
                continue
            }
            if (cursor == today) {
                // Today is still open — do not break the streak early.
                cursor = cursor.minusDays(1)
                continue
            }
            break // A past missed day without a freeze ends the streak.
        }
        return streak
    }

    /** The most recent scheduled day that is neither done nor frozen (freeze candidate). */
    fun latestMissedDay(
        today: LocalDate,
        completedDates: Set<LocalDate>,
        frozenDates: Set<LocalDate>,
        scheduleJson: String,
        lookbackDays: Int = 7,
    ): LocalDate? {
        val scheduled = parseSchedule(scheduleJson)
        for (offset in 0 until lookbackDays) {
            val date = today.minusDays(offset.toLong())
            if ((date.dayOfWeek.value - 1) in scheduled &&
                date !in completedDates && date !in frozenDates
            ) {
                return date
            }
        }
        return null
    }
}

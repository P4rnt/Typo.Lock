package com.typolock.domain.profile

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Insights screen math (Phase 14, deferred from §6.2). Pure: the data
 * layer maps Room rows into [InsightsCalculator.SessionFact]s and this
 * object derives every number the S?? Insights screen shows.
 */
object InsightsCalculator {

    /** One finished (ended) focus session, distilled for the math. */
    data class SessionFact(
        val startedAtEpochMs: Long,
        val endedAtEpochMs: Long,
        val plannedMin: Int,
        val modeId: String,
        val modeName: String,
        val status: String, // "completed" | "ended_early" | "parachute"
        val parachuteUsed: Boolean,
    ) {
        /** Actual focused minutes (completed sessions only count rows). */
        val actualMinutes: Int
            get() = ((endedAtEpochMs - startedAtEpochMs) / 60_000L).toInt().coerceAtLeast(0)

        val isCompleted: Boolean get() = status == "completed"
    }

    data class Insights(
        /** Focused minutes for each of the last 7 days, oldest → newest. */
        val last7DaysMinutes: List<Int>,
        /** Completed-session minutes over the last 28 days. */
        val last28Minutes: Int,
        /** Sessions ended in the last 28 days (any ending). */
        val sessionsLast28: Int,
        /** completed / ended, 0..1 (0 when no sessions). */
        val completionRate28: Float,
        /** Parachutes used in the last 28 days. */
        val parachutesLast28: Int,
        /** Day (within window) with most focused minutes, and its minutes. */
        val bestDay: LocalDate?,
        val bestDayMinutes: Int,
        /** Most-used completed mode (by minutes) in the window. */
        val topModeName: String?,
        val topModeMinutes: Int,
        /** Habit completions in the last 7 days / scheduled slots, 0..1. */
        val habitCompletionRate7: Float?,
        /** Total words across all notes. */
        val wordsTyped: Int,
    )

    fun compute(
        sessions: List<SessionFact>,
        habitCompletedLast7: Int,
        habitScheduledLast7: Int,
        wordsTyped: Int,
        today: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Insights {
        fun dayOf(epochMs: Long): LocalDate =
            Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()

        val completed = sessions.filter { it.isCompleted }
        val minutesByDay: Map<LocalDate, Int> = completed
            .groupBy { dayOf(it.endedAtEpochMs) }
            .mapValues { (_, rows) -> rows.sumOf { it.actualMinutes } }

        val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val last7Minutes = last7Days.map { minutesByDay[it] ?: 0 }

        val windowStart = today.minusDays(27)
        val inWindow = sessions.filter { dayOf(it.endedAtEpochMs) >= windowStart }
        val completedInWindow = inWindow.count { it.isCompleted }
        val last28Minutes = inWindow.filter { it.isCompleted }.sumOf { it.actualMinutes }
        val parachutes = inWindow.count { it.parachuteUsed || it.status == "parachute" }

        val bestEntry = minutesByDay.entries
            .filter { it.key >= windowStart }
            .maxByOrNull { it.value }

        val topMode = completed
            .filter { dayOf(it.endedAtEpochMs) >= windowStart }
            .groupBy { it.modeName }
            .mapValues { (_, rows) -> rows.sumOf { it.actualMinutes } }
            .maxByOrNull { it.value }

        return Insights(
            last7DaysMinutes = last7Minutes,
            last28Minutes = last28Minutes,
            sessionsLast28 = inWindow.size,
            completionRate28 = if (inWindow.isEmpty()) 0f else completedInWindow.toFloat() / inWindow.size,
            parachutesLast28 = parachutes,
            bestDay = bestEntry?.key,
            bestDayMinutes = bestEntry?.value ?: 0,
            topModeName = topMode?.key,
            topModeMinutes = topMode?.value ?: 0,
            habitCompletionRate7 = if (habitScheduledLast7 > 0) {
                habitCompletedLast7.toFloat() / habitScheduledLast7
            } else {
                null
            },
            wordsTyped = wordsTyped,
        )
    }
}

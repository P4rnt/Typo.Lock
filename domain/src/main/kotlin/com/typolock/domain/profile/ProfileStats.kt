package com.typolock.domain.profile

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

/** One completed session's contribution to the saved-hours math. */
data class SessionMinutes(
    val endedAtEpochMs: Long,
    val minutes: Int,
)

/** Everything S15 shows (Phase 10). Hours are pre-formatted labels. */
data class ProfileStats(
    val floors: Int = 0,
    val level: Level = Level.NOVICE,
    val floorsToNextLevel: Int? = null,
    val progressToNextLevel: Float = 0f,
    val hoursSaved: String = "0.0",
    val weeklyHoursSaved: String = "0.0",
    val parachutesLeft: Int = 0,
    val parachutesPerMonth: Int = 2,
    val bestStreakDays: Int = 0,
    val wordsTyped: Int = 0,
    val userName: String = "",
)

/**
 * Pure stats math for S15 (Phase 10) — unit-tested on the JVM.
 * Hours saved = actual completed-session minutes (PLAN decision D).
 */
object StatsCalculator {

    private val WHITESPACE = Regex("\\s+")

    fun totalMinutes(sessions: List<SessionMinutes>): Int =
        sessions.sumOf { it.minutes }

    /** Minutes from sessions that ended in the current Mon–Sun week. */
    fun weeklyMinutes(sessions: List<SessionMinutes>, nowEpochMs: Long): Int {
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(nowEpochMs).atZone(zone).toLocalDate()
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val sunday = monday.plusDays(6)
        return sessions
            .filter { session ->
                val day = Instant.ofEpochMilli(session.endedAtEpochMs)
                    .atZone(zone).toLocalDate()
                !day.isBefore(monday) && !day.isAfter(sunday)
            }
            .sumOf { it.minutes }
    }

    /** Parachutes burned in the current calendar month. */
    fun parachutesUsedThisMonth(
        parachuteUsedAtEpochMs: List<Long>,
        nowEpochMs: Long,
    ): Int {
        val zone = ZoneId.systemDefault()
        val thisMonth = YearMonth.from(Instant.ofEpochMilli(nowEpochMs).atZone(zone))
        return parachuteUsedAtEpochMs.count { epochMs ->
            YearMonth.from(Instant.ofEpochMilli(epochMs).atZone(zone)) == thisMonth
        }
    }

    /** Minutes → hours label with one decimal, e.g. 750 → "12.5". */
    fun formatHours(totalMinutes: Int): String =
        String.format(Locale.US, "%.1f", totalMinutes / 60.0)

    /** Avatar initials: "Aarav Shah" → "AS"; one word → its first letter; blank → "TL". */
    fun initialsOf(name: String): String {
        val parts = name.trim().split(WHITESPACE).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "TL"
        return if (parts.size == 1) {
            parts[0].take(1).uppercase()
        } else {
            (parts.first().first().toString() + parts.last().first()).uppercase()
        }
    }
}

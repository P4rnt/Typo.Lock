package com.typolock.data.widget

import androidx.compose.ui.graphics.Color
import com.typolock.database.entity.Habit as HabitEntity
import com.typolock.domain.habit.StreakCalculator
import com.typolock.domain.model.WidgetStyle
import com.typolock.domain.model.AppLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * S17 widget state + palettes (Phase 11). The mapping functions here
 * are pure so the action/state logic is unit-testable on the JVM.
 */

/** Color palettes for the widget styles (Paper / Carbon / Orange). */
data class WidgetPalette(
    val background: Color,
    val foreground: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
)

fun paletteFor(style: WidgetStyle): WidgetPalette = when (style) {
    WidgetStyle.PAPER -> WidgetPalette(
        background = Color(0xFFFBFAF6),
        foreground = Color(0xFF141414),
        muted = Color(0xFF6B6B70),
        accent = Color(0xFFFF4D00),
        onAccent = Color.White,
    )
    WidgetStyle.CARBON -> WidgetPalette(
        background = Color(0xFF1A1A1D),
        foreground = Color(0xFFF5F5F7),
        muted = Color(0xFF9A9AA0),
        accent = Color(0xFFFF5E1A),
        onAccent = Color.White,
    )
    WidgetStyle.ORANGE -> WidgetPalette(
        background = Color(0xFFFF4D00),
        foreground = Color.White,
        muted = Color(0xFFFFD9C7),
        accent = Color.White,
        onAccent = Color(0xFFFF4D00),
    )
}

/** What the 4×2 Focus widget shows right now. */
sealed interface FocusWidgetState {
    data class Running(val modeName: String, val endsAtEpochMs: Long) : FocusWidgetState
    data class NextEvent(val title: String, val startAtEpochMs: Long) : FocusWidgetState
    data object Idle : FocusWidgetState
}

fun resolveFocusState(
    runningModeName: String?,
    runningEndsAtEpochMs: Long?,
    nextEventTitle: String?,
    nextEventStartAtEpochMs: Long?,
): FocusWidgetState = when {
    runningModeName != null && runningEndsAtEpochMs != null ->
        FocusWidgetState.Running(runningModeName, runningEndsAtEpochMs)
    nextEventTitle != null && nextEventStartAtEpochMs != null ->
        FocusWidgetState.NextEvent(nextEventTitle, nextEventStartAtEpochMs)
    else -> FocusWidgetState.Idle
}

/** Clock time for widget labels, e.g. "4:30 PM". */
fun formatWidgetTime(epochMs: Long): String =
    DateTimeFormatter.ofPattern("h:mm a", Locale.US)
        .format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()))

/** One checkbox row of the 2×2 Habits widget. */
data class HabitWidgetRow(
    val habitId: Long,
    val title: String,
    val targetValue: Int,
    val completed: Boolean,
)

/** Habits scheduled on [today] (scheduleJson weekday index, Mon = 0). */
fun scheduledToday(habits: List<HabitEntity>, today: LocalDate): List<HabitEntity> =
    habits.filter { StreakCalculator.isScheduledOn(it.scheduleJson, today) }

fun buildHabitRows(
    scheduled: List<HabitEntity>,
    completedHabitIds: Set<Long>,
): List<HabitWidgetRow> = scheduled.map { habit ->
    HabitWidgetRow(
        habitId = habit.id,
        title = habit.title,
        targetValue = habit.targetValue,
        completed = habit.id in completedHabitIds,
    )
}

/** Typewriter quotes per language for the 4×1 widget (Phase 14:
 *  the Language setting now picks the quote voice — EN quotes, the
 *  original Hinglish set, or Hindi in Devanagari). */
val widgetQuotesHinglish: List<String> = listOf(
    "Shabd hi asal taakat hai.",
    "Ek page roz — saal bhar mein ek kitaab.",
    "Phone door, dhyaan paas.",
    "Likho, mitao, phir likho.",
    "Focus ek aadat hai, mood nahi.",
    "Chhota shuru karo, roz shuru karo.",
    "Mehnat dikhti nahi, nateeja dikhta hai.",
    "Apne shabd, apni duniya.",
    "Thama hua pal, likha hua pal.",
    "Der se aana bekaar hai — aana hi kaafi hai.",
)

val widgetQuotesEnglish: List<String> = listOf(
    "Words are the real power.",
    "One page a day — a book in a year.",
    "Phone away, attention here.",
    "Write, erase, write again.",
    "Focus is a habit, not a mood.",
    "Start small. Start daily.",
    "Effort is invisible. Results are not.",
    "Your words, your world.",
    "A held moment is a written moment.",
    "Late is useless — showing up is enough.",
)

val widgetQuotesHindi: List<String> = listOf(
    "शब्द ही असली ताकत हैं।",
    "रोज़ एक पन्ना — साल भर में एक किताब।",
    "फ़ोन दूर, ध्यान पास।",
    "लिखो, मिटाओ, फिर लिखो।",
    "ध्यान एक आदत है, मूड नहीं।",
    "छोटा शुरू करो, रोज़ शुरू करो।",
    "मेहनत दिखती नहीं, नतीजा दिखता है।",
    "अपने शब्द, अपनी दुनिया।",
    "रुका हुआ पल, लिखा हुआ पल।",
    "देर से आना बेकार है — आना ही काफ़ी है।",
)

fun quotesFor(language: AppLanguage): List<String> = when (language) {
    AppLanguage.EN -> widgetQuotesEnglish
    AppLanguage.HINGLISH -> widgetQuotesHinglish
    AppLanguage.HINDI -> widgetQuotesHindi
}

/** Back-compat: the original daily Hinglish rotation. */
fun quoteForDay(dayOfYear: Int): String = quoteForDay(dayOfYear, AppLanguage.HINGLISH)

fun quoteForDay(dayOfYear: Int, language: AppLanguage): String {
    val quotes = quotesFor(language)
    return quotes[((dayOfYear % quotes.size) + quotes.size) % quotes.size]
}

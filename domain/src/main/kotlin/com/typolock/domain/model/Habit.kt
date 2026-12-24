package com.typolock.domain.model

/** Habit definition. Mirrors the Room entity; [scheduleJson] holds weekdays. */
data class Habit(
    val id: Long = 0,
    val title: String,
    val iconKey: String,
    val scheduleJson: String,
    val targetType: String,
    val targetValue: Int,
    val reminderAt: Long? = null,
    val linkedFocusMode: String? = null,
    val sortOrder: Int = 0,
    val archivedAt: Long? = null,
) {
    companion object {
        const val TARGET_YES_NO = "yes_no"
        const val TARGET_COUNT = "count"
        const val TARGET_DURATION = "duration"
    }
}

/** One day's log for a habit. [source] is "manual" or "focus". */
data class HabitLog(
    val id: Long = 0,
    val habitId: Long,
    val localDate: String,
    val value: Int,
    val source: String,
    val completedAt: Long,
) {
    companion object {
        const val SOURCE_MANUAL = "manual"
        const val SOURCE_FOCUS = "focus"
    }
}

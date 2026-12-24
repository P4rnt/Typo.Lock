package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val iconKey: String,
    /** JSON array of weekdays, e.g. "[0,1,2,3,4,5,6]" for daily. */
    val scheduleJson: String,
    /** "yes_no" | "count" | "duration" */
    val targetType: String,
    val targetValue: Int,
    /** Epoch millis of the daily reminder, or null. */
    val reminderAt: Long? = null,
    /** Mode id that auto-ticks this habit on session complete, or null. */
    val linkedFocusMode: String? = null,
    /** PLAN table list missed sortOrder — reorder (Phase 7) needs it. */
    val sortOrder: Int = 0,
    /** Epoch millis when archived, or null while active. */
    val archivedAt: Long? = null,
) {
    companion object {
        const val TARGET_YES_NO = "yes_no"
        const val TARGET_COUNT = "count"
        const val TARGET_DURATION = "duration"
    }
}

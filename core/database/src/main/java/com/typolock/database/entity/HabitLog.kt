package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "localDate"], unique = true)],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    /** ISO local date, e.g. "2026-12-23". Timezone handled at the UI layer. */
    val localDate: String,
    val value: Int,
    /** "manual" | "focus" — focus means auto-ticked by a completed session. */
    val source: String,
    val completedAt: Long,
) {
    companion object {
        const val SOURCE_MANUAL = "manual"
        const val SOURCE_FOCUS = "focus"
    }
}

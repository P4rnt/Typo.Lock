package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * One streak freeze per habit per ISO week (Phase 7). [missedDate] is
 * the scheduled day the freeze saves; [weekStart] (Monday) enforces
 * the 1-per-week cap.
 */
@Entity(
    tableName = "streak_freezes",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class StreakFreeze(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val missedDate: String,
    val weekStart: String,
)

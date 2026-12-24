package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "planner_events",
    foreignKeys = [
        ForeignKey(
            entity = Mode::class,
            parentColumns = ["id"],
            childColumns = ["modeId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class PlannerEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startAt: Long,
    val endAt: Long,
    /** Category colour key, e.g. "orange" (study default). */
    val colourKey: String = "orange",
    val reminderAt: Long? = null,
    /** Auto-Block: start a focus session automatically at startAt. */
    val autoBlock: Boolean = false,
    val modeId: String? = null,
)

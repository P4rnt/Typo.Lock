package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    /** Null while the session is still running. */
    val endedAt: Long? = null,
    val plannedMin: Int,
    val modeId: String,
    /** "completed" | "ended_early" | "parachute" */
    val status: String,
    val strict: Boolean,
    val parachuteUsed: Boolean = false,
) {
    companion object {
        const val STATUS_RUNNING = "running"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_ENDED_EARLY = "ended_early"
        const val STATUS_PARACHUTE = "parachute"
    }
}

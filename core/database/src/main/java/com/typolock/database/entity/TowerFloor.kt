package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/** One completed focus session = one tower floor (PLAN default D8). */
@Entity(
    tableName = "tower_floors",
    foreignKeys = [
        ForeignKey(
            entity = FocusSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class TowerFloor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val builtAt: Long,
)

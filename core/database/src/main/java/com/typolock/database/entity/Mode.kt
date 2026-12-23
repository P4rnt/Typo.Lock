package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A focus mode (Study / Work / Sleep / Custom). PLAN table list did not
 * include a Mode table even though every other table references modeId —
 * this closes that gap. Built-in modes are seeded in Phase 3.
 */
@Entity(tableName = "modes")
data class Mode(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val defaultDurationMin: Int,
    val strictDefault: Boolean = false,
    /** "breathing" | "math" — friction-pause challenge for this mode. */
    val frictionType: String = "breathing",
    val isBuiltIn: Boolean = true,
    val createdAt: Long,
)

package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "block_rules",
    indices = [Index(value = ["packageName", "modeId"], unique = true)],
    foreignKeys = [
        ForeignKey(
            entity = Mode::class,
            parentColumns = ["id"],
            childColumns = ["modeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class BlockRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val label: String,
    val modeId: String,
    val enabled: Boolean = true,
)

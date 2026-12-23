package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.Fts4

/** FTS4 index over [Note.title] + [Note.body] for full-text search (Phase 9). */
@Fts4(tableName = "notes_fts", contentEntity = Note::class)
@Entity
data class NoteFts(
    val title: String,
    val body: String,
)

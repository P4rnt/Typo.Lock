package com.typolock.database.entity

import androidx.room.Entity
import androidx.room.Fts4

/** FTS4 index over [Note.title] + [Note.body] for full-text search (Phase 9). */
// Plain FTS4 (no contentEntity): Room 2.7.1 KSP query validation fails on
// content-entity FTS tables ("no such table: notes_fts"). Phase 9 will
// sync docid = Note.id explicitly on save. Table name lives on @Entity —
// @Fts4 has no tableName parameter.
@Fts4
@Entity(tableName = "notes_fts")
data class NoteFts(
    val title: String,
    val body: String,
)

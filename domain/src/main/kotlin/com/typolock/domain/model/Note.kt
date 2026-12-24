package com.typolock.domain.model

/**
 * A typewriter note (Phase 9). Mirrors the Room entity in
 * :core:database; wordCount is maintained by the repository on save.
 */
data class Note(
    val id: Long = 0,
    val title: String = "",
    val body: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val pinned: Boolean = false,
    val wordCount: Int = 0,
)

/** A hashtag attached to a note, parsed from its text on save. */
data class NoteTag(
    val tagId: String,
    val label: String,
)

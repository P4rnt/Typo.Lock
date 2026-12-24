package com.typolock.domain.repository

import com.typolock.domain.model.Note
import com.typolock.domain.model.NoteTag
import kotlinx.coroutines.flow.Flow

/** Notes store (Phase 9). Implementation lives in :data. */
interface NoteRepository {

    /** All notes, pinned first then most recently updated (S13 order). */
    fun observeNotes(): Flow<List<Note>>

    /** Notes carrying [tagId] (null = all notes), same order as [observeNotes]. */
    fun observeNotesByTag(tagId: String?): Flow<List<Note>>

    /** Every hashtag currently attached to any note, A–Z. */
    fun observeTags(): Flow<List<NoteTag>>

    /** Ids of notes matching [query] in the FTS4 index (title + body). */
    suspend fun searchIds(query: String): Set<Long>

    suspend fun getNote(id: Long): Note?

    /** Creates a blank note and returns its id (the editor always edits a saved row). */
    suspend fun createNote(): Long

    /**
     * Upserts [note]: recomputes the word count, refreshes updatedAt and
     * keeps the FTS index + hashtag links in sync. Returns the saved note.
     */
    suspend fun saveNote(note: Note): Note

    suspend fun setPinned(id: Long, pinned: Boolean)

    suspend fun deleteNote(id: Long)

    /** Re-inserts a previously deleted note unchanged (undo snackbar). */
    suspend fun restoreNote(note: Note)
}

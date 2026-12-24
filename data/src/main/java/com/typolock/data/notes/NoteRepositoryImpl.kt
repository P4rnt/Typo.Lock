package com.typolock.data.notes

import com.typolock.database.TypoLockDatabase
import com.typolock.database.dao.NoteDao
import com.typolock.database.dao.TagDao
import com.typolock.database.entity.Note as NoteEntity
import com.typolock.database.entity.NoteTag as NoteTagEntity
import com.typolock.database.entity.Tag
import com.typolock.domain.model.Note
import com.typolock.domain.model.NoteTag
import com.typolock.domain.notes.NoteText
import com.typolock.domain.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Notes backed by Room (Phase 9). The notes_fts FTS4 table is a plain
 * FTS4 index (no contentEntity — Room 2.7.1 KSP validation rejects
 * content-entity FTS), so this repository syncs `docid = note.id`
 * explicitly on every save/delete, and runs MATCH queries through the
 * open helper to stay clear of compile-time query validation.
 */
class NoteRepositoryImpl(
    private val database: TypoLockDatabase,
) : NoteRepository {

    private val noteDao: NoteDao = database.noteDao()
    private val tagDao: TagDao = database.tagDao()

    override fun observeNotes(): Flow<List<Note>> =
        noteDao.observeAll().map { notes -> notes.map { it.toDomain() } }

    override fun observeNotesByTag(tagId: String?): Flow<List<Note>> =
        if (tagId == null) {
            observeNotes()
        } else {
            tagDao.observeNotesForTag(tagId).map { notes -> notes.map { it.toDomain() } }
        }

    override fun observeTags(): Flow<List<NoteTag>> =
        tagDao.observeAll().map { tags ->
            tags.map { NoteTag(tagId = it.tagId, label = it.label) }
        }

    override suspend fun searchIds(query: String): Set<Long> {
        val match = NoteText.buildFtsMatchQuery(query) ?: return emptySet()
        return withContext(Dispatchers.IO) {
            runCatching {
                val ids = mutableSetOf<Long>()
                database.openHelper.readableDatabase
                    .query(
                        "SELECT rowid FROM notes_fts WHERE notes_fts MATCH ?",
                        arrayOf<Any?>(match),
                    )
                    .use { cursor ->
                        while (cursor.moveToNext()) ids += cursor.getLong(0)
                    }
                ids
            }.getOrDefault(emptySet())
        }
    }

    override suspend fun getNote(id: Long): Note? = noteDao.getById(id)?.toDomain()

    override suspend fun createNote(): Long {
        val now = System.currentTimeMillis()
        val id = noteDao.insert(NoteEntity(createdAt = now, updatedAt = now))
        syncFts(id, title = "", body = "")
        return id
    }

    override suspend fun saveNote(note: Note): Note {
        val stamped = note.copy(
            wordCount = NoteText.countWords(note.body),
            updatedAt = System.currentTimeMillis(),
        )
        val savedId = if (stamped.id == 0L) {
            noteDao.insert(stamped.toEntity())
        } else {
            noteDao.update(stamped.toEntity())
            stamped.id
        }
        val saved = stamped.copy(id = savedId)
        syncFts(saved.id, saved.title, saved.body)
        syncTags(saved.id, saved.title, saved.body)
        return saved
    }

    override suspend fun setPinned(id: Long, pinned: Boolean) {
        val entity = noteDao.getById(id) ?: return
        noteDao.update(entity.copy(pinned = pinned))
    }

    override suspend fun deleteNote(id: Long) {
        noteDao.deleteById(id)
        deleteFts(id)
    }

    override suspend fun restoreNote(note: Note) {
        noteDao.insert(note.toEntity())
        syncFts(note.id, note.title, note.body)
        syncTags(note.id, note.title, note.body)
    }

    // FTS4 sync — delete + re-insert is the safe FTS4 update pattern.

    private suspend fun syncFts(id: Long, title: String, body: String) {
        withContext(Dispatchers.IO) {
            val db = database.openHelper.writableDatabase
            db.execSQL("DELETE FROM notes_fts WHERE rowid = ?", arrayOf<Any?>(id))
            db.execSQL(
                "INSERT INTO notes_fts(rowid, title, body) VALUES (?, ?, ?)",
                arrayOf<Any?>(id, title, body),
            )
        }
    }

    private suspend fun deleteFts(id: Long) {
        withContext(Dispatchers.IO) {
            database.openHelper.writableDatabase
                .execSQL("DELETE FROM notes_fts WHERE rowid = ?", arrayOf<Any?>(id))
        }
    }

    private suspend fun syncTags(noteId: Long, title: String, body: String) {
        tagDao.deleteAllForNote(noteId)
        NoteText.extractTags("$title\n$body").forEach { tag ->
            tagDao.insertTag(Tag(tagId = tag, label = tag))
            tagDao.insertNoteTag(NoteTagEntity(noteId = noteId, tagId = tag))
        }
    }

    private fun NoteEntity.toDomain(): Note = Note(
        id = id,
        title = title,
        body = body,
        createdAt = createdAt,
        updatedAt = updatedAt,
        pinned = pinned,
        wordCount = wordCount,
    )

    private fun Note.toEntity(): NoteEntity = NoteEntity(
        id = id,
        title = title,
        body = body,
        createdAt = createdAt,
        updatedAt = updatedAt,
        pinned = pinned,
        wordCount = wordCount,
    )
}

package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.typolock.database.entity.Note
import com.typolock.database.entity.NoteTag
import com.typolock.database.entity.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNoteTag(noteTag: NoteTag)

    @Query("SELECT * FROM tags ORDER BY label ASC")
    fun observeAll(): Flow<List<Tag>>

    @Query("SELECT * FROM tags ORDER BY label ASC")
    suspend fun getAll(): List<Tag>

    @Query("SELECT t.* FROM tags t INNER JOIN note_tags nt ON nt.tagId = t.tagId WHERE nt.noteId = :noteId ORDER BY t.label ASC")
    suspend fun getTagsForNote(noteId: Long): List<Tag>

    @Query("DELETE FROM note_tags WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun deleteNoteTag(noteId: Long, tagId: String)

    @Query("SELECT * FROM note_tags")
    suspend fun getAllNoteTags(): List<NoteTag>

    @Query("DELETE FROM note_tags")
    suspend fun clearNoteTags()

    @Query("DELETE FROM tags")
    suspend fun clearTags()

    @Query("SELECT n.* FROM notes n INNER JOIN note_tags nt ON nt.noteId = n.id WHERE nt.tagId = :tagId ORDER BY n.pinned DESC, n.updatedAt DESC")
    fun observeNotesForTag(tagId: String): Flow<List<Note>>

    @Query("DELETE FROM note_tags WHERE noteId = :noteId")
    suspend fun deleteAllForNote(noteId: Long)
}

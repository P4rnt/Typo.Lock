package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.typolock.database.entity.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    suspend fun getAll(): List<Note>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE pinned = 1 ORDER BY updatedAt DESC")
    fun observePinned(): Flow<List<Note>>

    // TODO(Phase 9): full-text search via the notes_fts FTS4 index.
    // Room 2.7.1 KSP query validation fails on FTS tables
    // ("no such table: notes_fts"), so the query is reintroduced with
    // the notes feature and validated against a real database.

    @Query("DELETE FROM notes")
    suspend fun clearAll()
}

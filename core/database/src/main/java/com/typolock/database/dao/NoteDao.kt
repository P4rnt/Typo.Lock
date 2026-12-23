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

    /** Full-text search over title + body via the notes_fts FTS4 index. */
    @Query(
        "SELECT * FROM notes WHERE id IN " +
            "(SELECT docid FROM notes_fts WHERE notes_fts MATCH :query) " +
            "ORDER BY updatedAt DESC",
    )
    suspend fun searchFts(query: String): List<Note>

    @Query("DELETE FROM notes")
    suspend fun clearAll()
}

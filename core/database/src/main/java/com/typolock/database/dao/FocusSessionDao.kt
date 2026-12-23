package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.typolock.database.entity.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSession): Long

    @Update
    suspend fun update(session: FocusSession)

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    suspend fun getAll(): List<FocusSession>

    @Query("SELECT * FROM focus_sessions WHERE id = :id")
    suspend fun getById(id: Long): FocusSession?

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLast(): FocusSession?

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = \'completed\'")
    suspend fun getCompletedCount(): Int

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAll()
}

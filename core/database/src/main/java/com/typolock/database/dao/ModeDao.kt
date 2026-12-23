package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.typolock.database.entity.Mode
import kotlinx.coroutines.flow.Flow

@Dao
interface ModeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(modes: List<Mode>)

    /** Insert or replace — used by mode create/update. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mode: Mode)

    @Query("DELETE FROM modes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM modes ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<Mode>>

    @Query("SELECT * FROM modes ORDER BY createdAt ASC")
    suspend fun getAll(): List<Mode>

    @Query("SELECT * FROM modes WHERE id = :id")
    suspend fun getById(id: String): Mode?

    @Query("DELETE FROM modes")
    suspend fun clearAll()
}

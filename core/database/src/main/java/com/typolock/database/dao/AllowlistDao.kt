package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.typolock.database.entity.AllowlistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface AllowlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AllowlistItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AllowlistItem>)

    @Query("SELECT * FROM allowlist_items WHERE modeId = :modeId ORDER BY label ASC")
    fun observeForMode(modeId: String): Flow<List<AllowlistItem>>

    @Query("SELECT * FROM allowlist_items ORDER BY modeId ASC, label ASC")
    suspend fun getAll(): List<AllowlistItem>

    @Query("DELETE FROM allowlist_items WHERE packageName = :packageName AND modeId = :modeId")
    suspend fun delete(packageName: String, modeId: String)

    @Query("DELETE FROM allowlist_items WHERE modeId = :modeId")
    suspend fun deleteAllForMode(modeId: String)

    @Query("DELETE FROM allowlist_items")
    suspend fun clearAll()
}

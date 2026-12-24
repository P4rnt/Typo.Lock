package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.typolock.database.entity.BlockRule
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockRuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rule: BlockRule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<BlockRule>)

    @Query("SELECT * FROM block_rules WHERE modeId = :modeId ORDER BY label ASC")
    fun observeForMode(modeId: String): Flow<List<BlockRule>>

    @Query("SELECT * FROM block_rules ORDER BY modeId ASC, label ASC")
    suspend fun getAll(): List<BlockRule>

    @Query("UPDATE block_rules SET enabled = :enabled WHERE packageName = :packageName AND modeId = :modeId")
    suspend fun setEnabled(packageName: String, modeId: String, enabled: Boolean)

    @Query("DELETE FROM block_rules WHERE packageName = :packageName AND modeId = :modeId")
    suspend fun delete(packageName: String, modeId: String)

    @Query("DELETE FROM block_rules WHERE modeId = :modeId")
    suspend fun deleteAllForMode(modeId: String)

    @Query("DELETE FROM block_rules")
    suspend fun clearAll()
}

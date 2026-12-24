package com.typolock.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.typolock.database.entity.TowerFloor
import kotlinx.coroutines.flow.Flow

@Dao
interface TowerFloorDao {
    @Insert
    suspend fun insert(floor: TowerFloor): Long

    @Query("SELECT COUNT(*) FROM tower_floors")
    fun observeFloorCount(): Flow<Int>

    @Query("SELECT * FROM tower_floors ORDER BY builtAt ASC")
    fun observeAll(): Flow<List<TowerFloor>>

    @Query("SELECT * FROM tower_floors ORDER BY builtAt ASC")
    suspend fun getAll(): List<TowerFloor>

    @Query("DELETE FROM tower_floors")
    suspend fun clearAll()
}

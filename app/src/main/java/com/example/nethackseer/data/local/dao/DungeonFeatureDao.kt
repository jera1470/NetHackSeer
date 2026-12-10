package com.example.nethackseer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nethackseer.data.local.entity.DungeonFeatureEntity
import kotlinx.coroutines.flow.Flow

/**
 * The data access object for NetHack dungeon features.
 *
 * @see DungeonFeatureEntity
 */
@Dao
interface DungeonFeatureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DungeonFeatureEntity>)

    @Query("SELECT * FROM dungeon_features ORDER BY name ASC")
    fun getAll(): Flow<List<DungeonFeatureEntity>>

    @Query("SELECT name FROM dungeon_features ORDER BY name ASC")
    fun getAllNames(): Flow<List<String>>

    @Query("SELECT * FROM dungeon_features WHERE name LIKE :query ORDER BY name ASC")
    fun search(query: String): Flow<List<DungeonFeatureEntity>>

    @Query("SELECT * FROM dungeon_features WHERE name = :name LIMIT 1")
    fun getDungeonFeatureByName(name: String): Flow<DungeonFeatureEntity?>
}

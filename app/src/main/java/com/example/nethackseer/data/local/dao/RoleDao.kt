package com.example.nethackseer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nethackseer.data.local.entity.RoleEntity
import kotlinx.coroutines.flow.Flow

/**
 * The data access object for NetHack roles.
 *
 * @see RoleEntity
 */
@Dao
interface RoleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<RoleEntity>)

    @Query("SELECT * FROM roles ORDER BY name ASC")
    fun getAll(): Flow<List<RoleEntity>>

    @Query("SELECT name FROM roles ORDER BY name ASC")
    fun getAllNames(): Flow<List<String>>

    @Query("SELECT * FROM roles WHERE name LIKE :query OR code LIKE :query ORDER BY name ASC")
    fun search(query: String): Flow<List<RoleEntity>>

    @Query("SELECT * FROM roles WHERE name = :name LIMIT 1")
    fun getRoleByName(name: String): Flow<RoleEntity?>
}

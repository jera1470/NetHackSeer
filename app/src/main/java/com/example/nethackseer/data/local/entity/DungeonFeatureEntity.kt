package com.example.nethackseer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * An entity representing a dungeon feature (furniture, terrain, or trap) in the database.
 */
@Entity(tableName = "dungeon_features")
data class DungeonFeatureEntity(
    @PrimaryKey
    val name: String,
    val category: String, // "furniture", "terrain", or "trap" (for now only three)
    val symbol: String,
    val color: String,
    val summary: String = "",
    val description: String = "",
    val effects: String = ""
)

package com.example.nethackseer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * An entity representing a playable NetHack role in the database.
 */
@Entity(tableName = "roles")
data class RoleEntity(
    @PrimaryKey
    val name: String,
    val code: String,
    val symbol: String,
    val color: String,
    val alignments: String,
    val races: String,
    val questArtifact: String,
    val summary: String = "",
    val description: String = "",
    val notes: String = ""
)

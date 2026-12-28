package com.davidsimba.vintbeats.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_mixes")
data class SavedMixEntity(
    @PrimaryKey val playlistId: String,
    val title: String,
    val thumbnailUrl: String?,
    val artistId: String?,
    val artistName: String?,
    val savedAt: Long = System.currentTimeMillis(),
)

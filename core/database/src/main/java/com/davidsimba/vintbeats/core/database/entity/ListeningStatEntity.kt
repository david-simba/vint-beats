package com.davidsimba.vintbeats.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Lo que se ha escuchado de una canción: veces y tiempo. Las de artistas se calculan agrupando por artista. */
@Entity(tableName = "listening_stats")
data class ListeningStatEntity(
    @PrimaryKey val trackId: String,
    val title: String,
    val artist: String,
    val artistId: String?,
    val thumbnailUrl: String?,
    val plays: Int,
    val listenedMs: Long,
    val lastPlayedAt: Long,
)

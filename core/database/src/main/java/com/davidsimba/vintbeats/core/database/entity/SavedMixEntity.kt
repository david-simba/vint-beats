package com.davidsimba.vintbeats.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Acceso a una playlist de YouTube Music o a un "Lo mejor de" (mix de artista). No guarda canciones:
 * al abrirlo se vuelve a pedir, así siempre trae lo último.
 */
@Entity(tableName = "saved_mixes")
data class SavedMixEntity(
    @PrimaryKey val playlistId: String,
    val title: String,
    val thumbnailUrl: String?,
    val artistId: String?,
    val artistName: String?,
    val savedAt: Long = System.currentTimeMillis(),
)

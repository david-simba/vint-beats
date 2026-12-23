package com.davidsimba.vintbeats.core.model

/** Playlist o "Lo mejor de" guardado en la biblioteca como acceso: su contenido se pide al abrirlo. */
data class SavedMix(
    val playlistId: String,
    val title: String,
    val thumbnailUrl: String?,
    val artistId: String?,
    val artistName: String?,
    val savedAt: Long,
)

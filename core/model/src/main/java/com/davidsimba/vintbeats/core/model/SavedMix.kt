package com.davidsimba.vintbeats.core.model

data class SavedMix(
    val playlistId: String,
    val title: String,
    val thumbnailUrl: String?,
    val artistId: String?,
    val artistName: String?,
    val savedAt: Long,
)

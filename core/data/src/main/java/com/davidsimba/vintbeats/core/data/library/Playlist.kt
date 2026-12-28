package com.davidsimba.vintbeats.core.data.library

import com.davidsimba.vintbeats.core.model.SavedTrack

data class Playlist(
    val id: Int,
    val name: String,
    val trackCount: Int,
    val createdAt: Long,
    val coverImagePath: String? = null,
    val coverUrls: List<String> = emptyList(),
)

data class PlaylistInfo(val name: String, val coverImagePath: String?)

data class PlaylistWithTracks(
    val id: Int,
    val name: String,
    val tracks: List<SavedTrack>,
    val coverImagePath: String? = null,
)

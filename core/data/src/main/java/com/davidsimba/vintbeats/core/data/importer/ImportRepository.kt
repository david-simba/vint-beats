package com.davidsimba.vintbeats.core.data.importer

enum class ImportSource { Spotify, YouTubeMusic }

data class ImportTrack(
    val title: String,
    val artist: String,
    val id: String? = null,
    val albumImageUrl: String? = null,
    val artistId: String? = null,
)

data class ImportPreview(
    val source: ImportSource,
    val title: String,
    val thumbnailUrl: String?,
    val tracks: List<ImportTrack>,
)

class PlaylistUnavailableException : Exception()

interface ImportRepository {
    suspend fun fetchPlaylist(source: ImportSource, url: String): ImportPreview
}

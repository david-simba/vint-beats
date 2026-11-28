package com.davidsimba.vintbeats.core.data.importer

import com.davidsimba.vintbeats.core.network.BackendService
import javax.inject.Inject

/** Lee una playlist pública de Spotify con el endpoint `/spotify/playlist` del backend (las credenciales nunca van en la app). */
class SpotifyImportRepository @Inject constructor(
    private val backend: BackendService,
) {
    suspend fun fetchPlaylist(url: String): ImportPreview {
        val playlist = backend.getSpotifyPlaylist(url.trim())
        if (playlist == null || playlist.tracks.isEmpty()) throw PlaylistUnavailableException()
        return ImportPreview(
            source = ImportSource.Spotify,
            title = playlist.title,
            thumbnailUrl = playlist.thumbnailUrl,
            tracks = playlist.tracks.map { ImportTrack(title = it.title, artist = it.artist) },
        )
    }
}

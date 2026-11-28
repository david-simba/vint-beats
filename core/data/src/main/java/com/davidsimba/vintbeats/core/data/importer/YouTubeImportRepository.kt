package com.davidsimba.vintbeats.core.data.importer

import com.davidsimba.vintbeats.core.network.BackendService
import javax.inject.Inject

/** Lee una playlist pública de YouTube Music con el endpoint `/playlist/:id` del backend. */
class YouTubeImportRepository @Inject constructor(
    private val backend: BackendService,
) {
    private val listParam = Regex("[?&]list=([A-Za-z0-9_-]+)")

    suspend fun fetchPlaylist(url: String): ImportPreview {
        val id = listParam.find(url)?.groupValues?.get(1) ?: throw PlaylistUnavailableException()
        val detail = backend.getPlaylistDetail(id)
        if (detail == null || detail.tracks.isEmpty()) throw PlaylistUnavailableException()
        return ImportPreview(
            source = ImportSource.YouTubeMusic,
            title = detail.title,
            thumbnailUrl = detail.thumbnailUrl,
            tracks = detail.tracks.map {
                ImportTrack(
                    title = it.title,
                    artist = it.artist,
                    id = it.id,
                    albumImageUrl = it.albumImageUrl,
                    artistId = it.artistId,
                )
            },
        )
    }
}

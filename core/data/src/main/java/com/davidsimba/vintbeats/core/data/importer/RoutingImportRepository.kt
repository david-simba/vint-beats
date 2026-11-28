package com.davidsimba.vintbeats.core.data.importer

import javax.inject.Inject

/** Elige la implementación según el origen de la playlist. */
class RoutingImportRepository @Inject constructor(
    private val youTube: YouTubeImportRepository,
    private val spotify: SpotifyImportRepository,
) : ImportRepository {
    override suspend fun fetchPlaylist(source: ImportSource, url: String): ImportPreview = when (source) {
        ImportSource.YouTubeMusic -> youTube.fetchPlaylist(url)
        ImportSource.Spotify -> spotify.fetchPlaylist(url)
    }
}

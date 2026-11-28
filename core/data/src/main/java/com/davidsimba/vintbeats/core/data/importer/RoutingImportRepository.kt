package com.davidsimba.vintbeats.core.data.importer

import javax.inject.Inject

/** Elige la implementación según el origen: YouTube Music es real; Spotify sigue con datos de prueba hasta que el backend lo soporte. */
class RoutingImportRepository @Inject constructor(
    private val youTube: YouTubeImportRepository,
    private val fake: FakeImportRepository,
) : ImportRepository {
    override suspend fun fetchPlaylist(source: ImportSource, url: String): ImportPreview = when (source) {
        ImportSource.YouTubeMusic -> youTube.fetchPlaylist(url)
        ImportSource.Spotify -> fake.fetchPlaylist(source, url)
    }
}

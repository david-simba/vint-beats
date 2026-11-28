package com.davidsimba.vintbeats.core.data.importer

import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Implementación de prueba mientras el backend no lee playlists externas.
 * Un enlace que contenga "private" simula una playlist privada.
 */
class FakeImportRepository @Inject constructor() : ImportRepository {
    override suspend fun fetchPlaylist(source: ImportSource, url: String): ImportPreview {
        delay(1200)
        if (url.contains("private", ignoreCase = true)) throw PlaylistUnavailableException()
        return ImportPreview(
            source = source,
            title = "Mis favoritas de prueba",
            thumbnailUrl = null,
            tracks = List(12) { ImportTrack(title = "Canción ${it + 1}", artist = "Artista ${it % 4 + 1}") },
        )
    }
}

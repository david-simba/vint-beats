package com.davidsimba.vintbeats.core.data.importer

/** Servicios desde los que se puede importar una playlist. */
enum class ImportSource { Spotify, YouTubeMusic }

/** Canción leída de la playlist de origen; `id` viene lleno si ya está emparejada con Vint. */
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

/** La playlist es privada, no existe o el servicio no pudo leerla. */
class PlaylistUnavailableException : Exception()

/** Lee playlists externas. La implementación real vive en el backend, nunca con credenciales en la app. */
interface ImportRepository {
    suspend fun fetchPlaylist(source: ImportSource, url: String): ImportPreview
}

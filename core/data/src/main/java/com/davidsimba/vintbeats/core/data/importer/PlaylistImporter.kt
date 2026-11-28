package com.davidsimba.vintbeats.core.data.importer

import com.davidsimba.vintbeats.core.data.library.PlaylistRepository
import com.davidsimba.vintbeats.core.data.library.TrackRepository
import com.davidsimba.vintbeats.core.data.search.SearchRepository
import com.davidsimba.vintbeats.core.model.Track
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

/** `playlistId` es null cuando no se encontró ninguna canción y por eso no se creó la playlist. */
data class ImportResult(
    val playlistId: Int?,
    val found: Int,
    val total: Int,
    val notFound: List<ImportTrack>,
)

enum class ImportItemState { Searching, Found, NotFound }

/** Estado de una canción durante la importación; `coverUrl` es la portada de origen o, si no hay, la de Vint. */
data class ImportTrackStatus(
    val index: Int,
    val track: ImportTrack,
    val state: ImportItemState,
    val coverUrl: String?,
)

/** Empareja cada canción importada con Vint y crea la playlist en la biblioteca del usuario. */
class PlaylistImporter @Inject constructor(
    private val searchRepository: SearchRepository,
    private val trackRepository: TrackRepository,
    private val playlistRepository: PlaylistRepository,
) {
    /** `onStatus` avisa de cada canción: "buscando" y luego "encontrada" o "no encontrada". La playlist se crea al final, solo si hay canciones. */
    suspend fun import(preview: ImportPreview, onStatus: (ImportTrackStatus) -> Unit): ImportResult {
        val matched = LinkedHashMap<String, Track>()
        val notFound = mutableListOf<ImportTrack>()
        var found = 0
        preview.tracks.forEachIndexed { index, imported ->
            val track = if (imported.id != null) {
                Track(
                    id = imported.id,
                    title = imported.title,
                    artist = imported.artist,
                    albumImageUrl = imported.albumImageUrl,
                    previewUrl = null,
                    artistId = imported.artistId,
                )
            } else {
                onStatus(ImportTrackStatus(index, imported, ImportItemState.Searching, imported.albumImageUrl))
                match(imported)
            }
            if (track != null) {
                found++
                matched.putIfAbsent(track.id, track)
                onStatus(
                    ImportTrackStatus(index, imported, ImportItemState.Found, imported.albumImageUrl ?: track.albumImageUrl),
                )
            } else {
                notFound += imported
                onStatus(ImportTrackStatus(index, imported, ImportItemState.NotFound, imported.albumImageUrl))
            }
        }
        if (matched.isEmpty()) return ImportResult(null, 0, preview.tracks.size, notFound)

        val playlistId = playlistRepository.createPlaylist(preview.title)
        matched.values.forEach { track ->
            trackRepository.saveTrack(track, null)
            trackRepository.getTrackByVideoId(track.id)?.let { playlistRepository.addTrackToPlaylist(playlistId, it.id) }
        }
        return ImportResult(playlistId, found, preview.tracks.size, notFound)
    }

    private suspend fun match(imported: ImportTrack): Track? = try {
        searchRepository.searchTracks("${imported.title} ${imported.artist}").firstOrNull()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

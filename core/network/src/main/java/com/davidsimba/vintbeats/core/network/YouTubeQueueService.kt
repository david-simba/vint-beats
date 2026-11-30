package com.davidsimba.vintbeats.core.network

import com.davidsimba.vintbeats.core.model.Track
import javax.inject.Inject

class YouTubeQueueService @Inject constructor(
    private val backendService: BackendService
) {
    /**
     * "A continuación" de [track]. Si el endpoint `/queue` falla o viene vacío, se completa con
     * canciones del mismo artista (y, si no alcanza, del mismo título) vía búsqueda.
     */
    suspend fun getUpNextTracks(track: Track): List<Track> {
        val queue = backendService.getQueue(track.id).filter { it.id != track.id }
        if (queue.isNotEmpty()) return queue
        return fallbackTracks(track)
    }

    private suspend fun fallbackTracks(track: Track): List<Track> {
        val mainArtist = track.artist.split(",", "&", " feat.", " ft.", " x ").first().trim()
        val queries = listOfNotNull(
            mainArtist.takeIf { it.isNotEmpty() },
            "${track.title} $mainArtist".trim().takeIf { it.isNotEmpty() },
        )
        val result = LinkedHashMap<String, Track>()
        for (q in queries) {
            runCatching { backendService.searchSongs(q, limit = 20) }.getOrNull().orEmpty()
                .filter { it.id != track.id }
                .forEach { result.putIfAbsent(it.id, it) }
            if (result.size >= MIN_FALLBACK) break
        }
        return result.values.take(MAX_FALLBACK)
    }

    private companion object {
        const val MIN_FALLBACK = 10
        const val MAX_FALLBACK = 20
    }
}

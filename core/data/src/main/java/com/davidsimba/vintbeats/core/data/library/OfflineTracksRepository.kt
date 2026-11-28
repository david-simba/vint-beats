package com.davidsimba.vintbeats.core.data.library

import com.davidsimba.vintbeats.core.common.CachedAudioIndex
import com.davidsimba.vintbeats.core.data.recent.RecentlyPlayedRepository
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.model.toTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Lo que suena sin internet, en dos listas que no se repiten entre sí. */
data class OfflineLists(
    /** Canciones descargadas (archivo local). */
    val downloaded: List<Track> = emptyList(),
    /** Canciones escuchadas completas que siguen en la caché de audio y no están descargadas. */
    val cached: List<Track> = emptyList(),
)

@Singleton
class OfflineTracksRepository @Inject constructor(
    private val trackRepository: TrackRepository,
    private val recentlyPlayed: RecentlyPlayedRepository,
    private val cachedAudio: CachedAudioIndex,
) {
    fun lists(): Flow<OfflineLists> = combine(
        trackRepository.getDownloadedTracks(),
        recentlyPlayed.getRecent(RECENT_LIMIT),
    ) { downloaded, recent ->
        val local = downloaded
            .filter { !it.isDownloading && !it.audioFilePath.isNullOrEmpty() && File(it.audioFilePath!!).exists() }
            .map { it.toTrack() }
        val localIds = local.map { it.id }.toSet()
        val cached = recent
            .filter { it.trackId !in localIds && cachedAudio.isCached(it.trackId) }
            .map { Track(it.trackId, it.title, it.artist, it.thumbnailUrl, previewUrl = null) }
        OfflineLists(downloaded = local, cached = cached)
    }.flowOn(Dispatchers.IO)

    fun cached(): Flow<List<Track>> = lists().map { it.cached }

    private companion object {
        const val RECENT_LIMIT = 300
    }
}

package com.davidsimba.vintbeats.core.data.library

import com.davidsimba.vintbeats.core.common.CachedAudioIndex
import com.davidsimba.vintbeats.core.data.recent.RecentlyPlayedRepository
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.model.toTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Canciones que suenan sin internet: las descargadas (archivo local) y las que ya se escucharon completas
 * y siguen en la caché de audio. Las descargadas van primero.
 */
@Singleton
class OfflineTracksRepository @Inject constructor(
    private val trackRepository: TrackRepository,
    private val recentlyPlayed: RecentlyPlayedRepository,
    private val cachedAudio: CachedAudioIndex,
) {
    fun tracks(): Flow<List<Track>> = combine(
        trackRepository.getDownloadedTracks(),
        recentlyPlayed.getRecent(RECENT_LIMIT),
    ) { downloaded, recent ->
        val local = downloaded
            .filter { !it.isDownloading && !it.audioFilePath.isNullOrEmpty() && File(it.audioFilePath!!).exists() }
            .map { it.toTrack() }
        val cached = recent
            .filter { cachedAudio.isCached(it.trackId) }
            .map { Track(it.trackId, it.title, it.artist, it.thumbnailUrl, previewUrl = null) }
        (local + cached).distinctBy { it.id }
    }.flowOn(Dispatchers.IO)

    private companion object {
        const val RECENT_LIMIT = 300
    }
}

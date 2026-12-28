package com.davidsimba.vintbeats.feature.player.contract

import com.davidsimba.vintbeats.core.model.LyricLine
import com.davidsimba.vintbeats.core.model.Track
import kotlinx.coroutines.flow.Flow

interface StreamResolver {
    suspend fun resolve(trackId: String): String

    suspend fun prefetch(trackId: String)

    fun invalidate(trackId: String)
}

interface ArtistLookup {
    suspend fun artistId(name: String): String?
}

interface LyricsProvider {
    suspend fun syncedLyrics(title: String, artist: String): List<LyricLine>
}

interface UpNextProvider {
    suspend fun upNext(track: Track): List<Track>
}

data class TrackLibraryStatus(
    val isFavorite: Boolean = false,
    val isDownloading: Boolean = false,
    val localAudioPath: String? = null,
) {
    val hasLocalFile: Boolean get() = !localAudioPath.isNullOrEmpty()
}

interface PlayerLibrary {
    fun status(trackId: String): Flow<TrackLibraryStatus>

    suspend fun toggleFavorite(track: Track)

    suspend fun download(track: Track, streamUrl: String?)
}

interface PlayerSettings {

    val coverAsBackground: Flow<Boolean>
    suspend fun setCoverAsBackground(asBackground: Boolean)

    val analyticsEnabled: Flow<Boolean>
}

interface PlaybackObserver {
    suspend fun onTrackStarted(track: Track)

    suspend fun onListened(track: Track, ms: Long, countsAsPlay: Boolean)
}

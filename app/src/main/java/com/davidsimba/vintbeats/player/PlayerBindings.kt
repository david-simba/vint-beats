package com.davidsimba.vintbeats.player

import com.davidsimba.vintbeats.core.model.LyricLine
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.network.BackendService
import com.davidsimba.vintbeats.core.network.LrcLibService
import com.davidsimba.vintbeats.core.network.YouTubeQueueService
import com.davidsimba.vintbeats.core.data.recent.RecentlyPlayedRepository
import com.davidsimba.vintbeats.core.data.stats.ListeningStatsRepository
import com.davidsimba.vintbeats.core.data.library.TrackRepository
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import com.davidsimba.vintbeats.feature.player.contract.ArtistLookup
import com.davidsimba.vintbeats.feature.player.contract.LyricsProvider
import com.davidsimba.vintbeats.feature.player.contract.PlaybackObserver
import com.davidsimba.vintbeats.feature.player.contract.PlayerLibrary
import com.davidsimba.vintbeats.feature.player.contract.PlayerSettings
import com.davidsimba.vintbeats.feature.player.contract.StreamResolver
import com.davidsimba.vintbeats.feature.player.contract.TrackLibraryStatus
import com.davidsimba.vintbeats.feature.player.contract.UpNextProvider
import com.davidsimba.vintbeats.core.data.download.DownloadScheduler
import com.davidsimba.vintbeats.core.data.stream.YouTubeStreamService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import javax.inject.Inject

/** NewPipe como fuente principal y el backend como respaldo (ver [YouTubeStreamService]). */
class AppStreamResolver @Inject constructor(
    private val streamService: YouTubeStreamService,
    private val backendService: BackendService,
) : StreamResolver {
    // URLs ya resueltas: repetir o pasar a una canción preparada no vuelve a esperar a NewPipe.
    private val resolved = ConcurrentHashMap<String, Pair<String, Long>>()
    // Resoluciones en curso, con su propio scope: si el player pide una que se está preparando, se suma a ella.
    private val inFlight = ConcurrentHashMap<String, Deferred<String>>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun cached(trackId: String): String? {
        val (url, at) = resolved[trackId] ?: return null
        if (System.currentTimeMillis() - at > URL_TTL_MS) {
            resolved.remove(trackId)
            return null
        }
        return url
    }

    override suspend fun resolve(trackId: String): String {
        cached(trackId)?.let { return it }
        val request = inFlight.computeIfAbsent(trackId) {
            scope.async(start = CoroutineStart.LAZY) {
                val started = System.currentTimeMillis()
                try {
                    streamService.getAudioStreamUrl(trackId).also {
                        resolved[trackId] = it to System.currentTimeMillis()
                        Log.d("StreamResolver", "[$trackId] resolved in ${System.currentTimeMillis() - started} ms")
                    }
                } finally {
                    inFlight.remove(trackId)
                }
            }
        }
        return request.await()
    }

    /** Solo resuelve con el extractor: el backend se usa de respaldo y no debe descargar audio que nadie escucha. */
    override suspend fun prefetch(trackId: String) {
        runCatching { resolve(trackId) }
    }

    override fun invalidate(trackId: String) {
        resolved.remove(trackId)
    }

    private companion object {
        /** Las URLs de stream caducan en horas; 30 minutos es seguro de sobra. */
        const val URL_TTL_MS = 30 * 60 * 1000L
    }
}

/** Letras del backend y, si no hay, de LrcLib. */
class AppLyricsProvider @Inject constructor(
    private val backendService: BackendService,
    private val lrcLibService: LrcLibService,
) : LyricsProvider {
    override suspend fun syncedLyrics(title: String, artist: String): List<LyricLine> {
        val fromBackend = backendService.getLyrics(title, artist)
        if (fromBackend.isNotEmpty()) return fromBackend
        return lrcLibService.getSyncedLyrics(title, artist)
    }
}

/** Busca al artista por su nombre; con varios artistas ("A, B" o "A & B") usa el primero. */
class AppArtistLookup @Inject constructor(
    private val backendService: BackendService,
) : ArtistLookup {
    override suspend fun artistId(name: String): String? {
        val main = name.split(",", "&", " feat.", " ft.", " x ").first().trim()
        if (main.isEmpty()) return null
        val results = runCatching { backendService.searchArtists(main, limit = 5) }.getOrNull().orEmpty()
        return (results.firstOrNull { it.name.equals(main, ignoreCase = true) } ?: results.firstOrNull())?.id
    }
}

class AppUpNextProvider @Inject constructor(
    private val queueService: YouTubeQueueService,
) : UpNextProvider {
    override suspend fun upNext(track: Track): List<Track> = queueService.getUpNextTracks(track)
}

/** Puente entre el player y la biblioteca del usuario (favoritos y descargas). */
class AppPlayerLibrary @Inject constructor(
    private val repository: TrackRepository,
    private val scheduler: DownloadScheduler,
    private val prefs: OnboardingPreferences,
) : PlayerLibrary {

    override fun status(trackId: String): Flow<TrackLibraryStatus> =
        repository.getAllTracks()
            .map { tracks ->
                val saved = tracks.find { it.trackId == trackId }
                TrackLibraryStatus(
                    isFavorite = saved?.isFavorite == true,
                    isDownloading = saved?.isDownloading == true,
                    localAudioPath = saved?.audioFilePath,
                )
            }
            .distinctUntilChanged()

    override suspend fun toggleFavorite(track: Track) {
        val wasFavorite = repository.isFavoriteTrack(track.id)
        repository.toggleFavorite(track)
        if (!wasFavorite && prefs.autoDownloadFavorites.first()) {
            val alreadyDownloaded = !repository.getTrackByVideoId(track.id)?.audioFilePath.isNullOrEmpty()
            if (!alreadyDownloaded) scheduler.enqueue(track)
        }
    }

    // La descarga se hace en segundo plano; el enlace de stream se pide de nuevo allí porque puede caducar.
    override suspend fun download(track: Track, streamUrl: String?) = scheduler.enqueue(track)
}

class AppPlayerSettings @Inject constructor(
    private val prefs: OnboardingPreferences,
) : PlayerSettings {
    override val coverAsBackground: Flow<Boolean> = prefs.coverAsBackground
    override suspend fun setCoverAsBackground(asBackground: Boolean) = prefs.setCoverAsBackground(asBackground)
    override val analyticsEnabled: Flow<Boolean> = prefs.analyticsEnabled
}

class AppPlaybackObserver @Inject constructor(
    private val recentlyPlayed: RecentlyPlayedRepository,
    private val stats: ListeningStatsRepository,
) : PlaybackObserver {
    override suspend fun onTrackStarted(track: Track) = recentlyPlayed.save(track)

    override suspend fun onListened(track: Track, ms: Long, countsAsPlay: Boolean) = stats.record(track, ms, countsAsPlay)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PlayerBindings {
    @Binds abstract fun streamResolver(impl: AppStreamResolver): StreamResolver
    @Binds abstract fun lyricsProvider(impl: AppLyricsProvider): LyricsProvider
    @Binds abstract fun upNextProvider(impl: AppUpNextProvider): UpNextProvider
    @Binds abstract fun artistLookup(impl: AppArtistLookup): ArtistLookup
    @Binds abstract fun playerLibrary(impl: AppPlayerLibrary): PlayerLibrary
    @Binds abstract fun playerSettings(impl: AppPlayerSettings): PlayerSettings
    @Binds abstract fun playbackObserver(impl: AppPlaybackObserver): PlaybackObserver
}

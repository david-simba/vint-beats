package com.davidsimba.vintbeats.feature.player.ui

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.davidsimba.vintbeats.core.model.JamCommand
import com.davidsimba.vintbeats.core.model.JamNotFoundException
import com.davidsimba.vintbeats.core.model.JamSnapshot
import com.davidsimba.vintbeats.feature.player.R
import com.davidsimba.vintbeats.feature.player.contract.JamClient
import android.os.SystemClock
import kotlinx.coroutines.CancellationException
import kotlin.math.abs
import com.davidsimba.vintbeats.core.common.QueueController
import com.davidsimba.vintbeats.core.model.LyricLine
import com.davidsimba.vintbeats.core.common.CachedAudioIndex
import com.davidsimba.vintbeats.core.common.Connectivity
import com.davidsimba.vintbeats.core.common.SnackbarController
import com.davidsimba.vintbeats.core.common.SnackbarEvent
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.player.contract.ArtistLookup
import com.davidsimba.vintbeats.feature.player.contract.LyricsProvider
import com.davidsimba.vintbeats.feature.player.contract.PlaybackObserver
import com.davidsimba.vintbeats.feature.player.contract.PlayerLibrary
import com.davidsimba.vintbeats.feature.player.contract.PlayerSettings
import com.davidsimba.vintbeats.feature.player.contract.StreamResolver
import com.davidsimba.vintbeats.feature.player.contract.TrackLibraryStatus
import com.davidsimba.vintbeats.feature.player.contract.UpNextProvider
import com.davidsimba.vintbeats.feature.player.widget.NowPlayingWidgetUpdater
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Reproduce una cola de [Track]. No sabe de biblioteca, descargas ni de dónde sale el audio:
 * todo eso entra por las interfaces de `feature.player.contract`.
 */
@HiltViewModel
class PlaybackViewModel @OptIn(UnstableApi::class)
@Inject constructor(
    private val streamResolver: StreamResolver,
    private val lyricsProvider: LyricsProvider,
    private val upNextProvider: UpNextProvider,
    private val artistLookup: ArtistLookup,
    private val library: PlayerLibrary,
    private val settings: PlayerSettings,
    private val observer: PlaybackObserver,
    private val sessionPreferences: PlayerSessionPreferences,
    private val widgetUpdater: NowPlayingWidgetUpdater,
    private val cachedAudio: CachedAudioIndex,
    private val connectivity: Connectivity,
    private val jamClient: JamClient,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var mediaController: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>
    private var currentStreamUrl: String? = null

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    val currentlyPlayingTrackId: StateFlow<String?> = _currentTrack
        .map { it?.id }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Estado de la canción actual en la biblioteca (favorito, descarga, archivo local). */
    @OptIn(ExperimentalCoroutinesApi::class)
    val libraryStatus: StateFlow<TrackLibraryStatus> = currentlyPlayingTrackId
        .flatMapLatest { id -> if (id == null) flowOf(TrackLibraryStatus()) else library.status(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TrackLibraryStatus())

    val isFavorite: StateFlow<Boolean> = libraryStatus
        .map { it.isFavorite }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isDownloading: StateFlow<Boolean> = libraryStatus
        .map { it.isDownloading }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val hasLocalFile: StateFlow<Boolean> = libraryStatus
        .map { it.hasLocalFile }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _playerState = MutableStateFlow<PlayerState>(PlayerState.Idle)
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _syncedLyrics = MutableStateFlow<List<LyricLine>>(emptyList())
    val syncedLyrics: StateFlow<List<LyricLine>> = _syncedLyrics.asStateFlow()

    private val _isLoadingLyrics = MutableStateFlow(false)
    val isLoadingLyrics: StateFlow<Boolean> = _isLoadingLyrics.asStateFlow()

    private val _queue = MutableStateFlow<List<Track>>(emptyList())
    val queue: StateFlow<List<Track>> = _queue.asStateFlow()

    private val _isQueueLoading = MutableStateFlow(false)
    val isQueueLoading: StateFlow<Boolean> = _isQueueLoading.asStateFlow()

    private val _history = MutableStateFlow<List<Track>>(emptyList())
    val history: StateFlow<List<Track>> = _history.asStateFlow()

    private val analyticsEnabled: StateFlow<Boolean> = settings.analyticsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val coverAsBackground: StateFlow<Boolean> = settings.coverAsBackground
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _originalQueue = MutableStateFlow<List<Track>>(emptyList())

    private val _playingFrom = MutableStateFlow<PlayingFrom?>(null)
    val playingFrom: StateFlow<PlayingFrom?> = _playingFrom.asStateFlow()

    fun setPlayingFrom(source: PlayingFrom?) { _playingFrom.value = source }

    private val artistIdByName = mutableMapOf<String, String>()

    /** Id del artista de [track]: el que trae la canción o, si falta, el que se encuentra por su nombre. */
    suspend fun resolveArtistId(track: Track): String? {
        track.artistId?.let { return it }
        artistIdByName[track.artist]?.let { return it }
        return artistLookup.artistId(track.artist)?.also { artistIdByName[track.artist] = it }
    }

    /**
     * Se ejecuta con la canción ya resuelta y justo antes de reproducirla (lo usa el DJ para hablar antes de cada tema).
     * Si el usuario salta de canción mientras corre, la corrutina se cancela.
     */
    var beforePlayHook: (suspend (Track) -> Unit)? = null

    // El volumen real es el producto de dos niveles independientes: el del DJ hablando (duck)
    // y el del fundido entre canciones (fade).
    private var duckLevel = 1f
    private var fadeLevel = 1f
    private var duckJob: Job? = null
    private var fadeInJob: Job? = null
    private var endFadeJob: Job? = null

    /** Con el DJ activo: cada canción se desvanece al final y la siguiente entra con un fundido. */
    var fadeBetweenTracks = false
        private set

    private fun applyVolume() {
        mediaController?.volume = duckLevel * fadeLevel
    }

    /** Activa o desactiva los fundidos entre canciones (el DJ lo enciende al empezar y lo apaga al parar). */
    fun setFadeBetweenTracks(enabled: Boolean) {
        if (fadeBetweenTracks == enabled) return
        fadeBetweenTracks = enabled
        fadeInJob?.cancel()
        endFadeJob?.cancel()
        fadeLevel = 1f
        viewModelScope.launch(Dispatchers.Main) { applyVolume() }
        if (enabled && mediaController?.isPlaying == true) startEndFade()
    }

    /**
     * Baja el volumen del reproductor (o lo restaura) con un fundido corto. El DJ lo usa para
     * que la canción suene por debajo mientras habla.
     */
    fun setDucked(ducked: Boolean) {
        duckJob?.cancel()
        duckJob = viewModelScope.launch(Dispatchers.Main) {
            val target = if (ducked) DUCKED_VOLUME else 1f
            val from = duckLevel
            val steps = if (ducked) 4 else 12
            Log.d(TAG, "setDucked($ducked): volume $from -> $target")
            for (i in 1..steps) {
                duckLevel = from + (target - from) * i / steps
                applyVolume()
                delay(50)
            }
        }
    }

    /** Entrada suave de la canción que acaba de empezar. */
    private fun startFadeIn() {
        Log.d(TAG, "fade-in start")
        fadeInJob?.cancel()
        fadeLevel = 0f
        applyVolume()
        fadeInJob = viewModelScope.launch(Dispatchers.Main) {
            val steps = (FADE_IN_MS / FADE_STEP_MS).toInt()
            for (i in 1..steps) {
                delay(FADE_STEP_MS)
                fadeLevel = i.toFloat() / steps
                applyVolume()
            }
        }
    }

    /** Vigila el final de la canción y baja el volumen en los últimos [FADE_OUT_MS]. */
    private fun startEndFade() {
        endFadeJob?.cancel()
        if (!fadeBetweenTracks) return
        endFadeJob = viewModelScope.launch(Dispatchers.Main) {
            while (true) {
                val controller = mediaController
                val duration = controller?.duration ?: C_TIME_UNSET
                if (controller != null && duration > 0) {
                    val remaining = duration - controller.currentPosition
                    if (remaining <= FADE_OUT_MS) {
                        if (fadeLevel >= 1f) Log.d(TAG, "fade-out start (remaining ${remaining}ms)")
                        fadeLevel = (remaining.toFloat() / FADE_OUT_MS).coerceIn(0f, 1f)
                        applyVolume()
                    } else if (fadeLevel < 1f && fadeInJob?.isActive != true) {
                        // Se volvió atrás en la canción tras empezar a desvanecerse.
                        fadeLevel = 1f
                        applyVolume()
                    }
                }
                delay(FADE_STEP_MS)
            }
        }
    }

    // ── Escuchar juntos ─────────────────────────────────────────────────────
    // Dentro de una sala manda el servidor: las acciones del usuario se le envían como órdenes
    // y el reproductor local solo sigue los estados que llegan.

    private val _jam = MutableStateFlow<JamState?>(null)
    val jam: StateFlow<JamState?> = _jam.asStateFlow()

    private var room: JamSnapshot? = null
    private var roomReceivedAt = 0L
    private var roomJob: Job? = null
    private var loadingId: String? = null

    // Estadísticas de escucha (solo si el usuario las activó): tiempo de la canción actual y si ya contó.
    private var statsTrackId: String? = null
    private var statsListenedMs = 0L
    private var statsPlayCounted = false

    /** Canción que ya se reintentó tras un fallo, para no entrar en bucle. Se limpia cuando suena. */
    private var retriedTrackId: String? = null
    /** Tras cargar o reanudar, volver a alinear en cuanto suene (cargar tarda unos segundos). */
    private var pendingAlign = false

    fun jamLink(id: String): String = jamClient.link(id)

    /** Abre una sala con lo que hay en el reproductor. Devuelve el mensaje de error, si lo hay. */
    suspend fun createJam(): Int? = jamRequest {
        val before = _history.value.takeLast(50)
        val current = _currentTrack.value
        val tracks = (before + listOfNotNull(current) + _queue.value).take(300)
        val controller = mediaController
        val loaded = controller != null && current != null && controller.currentMediaItem?.mediaId == current.id
        val snapshot = jamClient.create(
            queue = tracks,
            index = if (current == null) 0 else before.size,
            playing = loaded && controller?.playWhenReady == true,
            position = if (loaded) (controller?.currentPosition ?: 0L) / 1000.0 else 0.0,
        )
        connectJam(snapshot.id)
    }

    /** [input] es el código de la sala o su enlace. */
    suspend fun joinJam(input: String): Int? {
        val id = input.trim().trimEnd('/').substringAfterLast('/').lowercase()
        if (!JAM_ID.matches(id)) return R.string.jam_not_found
        return jamRequest {
            jamClient.read(id)
            connectJam(id)
        }
    }

    private suspend fun jamRequest(block: suspend () -> Unit): Int? = try {
        block()
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: JamNotFoundException) {
        R.string.jam_not_found
    } catch (e: Exception) {
        Log.e(TAG, "jam request failed", e)
        R.string.jam_error
    }

    private fun connectJam(id: String) {
        roomJob?.cancel()
        _jam.value = JamState(id)
        beforePlayHook = null
        setFadeBetweenTracks(false)
        setDucked(false)
        queueFetchJob?.cancel()
        _isQueueLoading.value = false
        _shuffleEnabled.value = false
        _originalQueue.value = emptyList()
        _repeatMode.value = Player.REPEAT_MODE_OFF
        mediaController?.repeatMode = Player.REPEAT_MODE_OFF
        _playingFrom.value = null
        roomJob = viewModelScope.launch {
            var lastRev = 0L
            while (true) {
                try {
                    jamClient.events(id).collect { snapshot ->
                        if (snapshot.rev > lastRev) {
                            lastRev = snapshot.rev
                            applySnapshot(snapshot)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: JamNotFoundException) {
                    endJam()
                    return@launch
                } catch (e: Exception) {
                    Log.w(TAG, "jam stream lost, retrying: ${e.message}")
                }
                _jam.value = _jam.value?.copy(connected = false)
                delay(2_000)
            }
        }
    }

    /** Sale de la sala; lo que suena sigue sonando solo en este teléfono. */
    fun leaveJam() {
        roomJob?.cancel()
        room = null
        pendingAlign = false
        _jam.value = null
    }

    private fun endJam() {
        leaveJam()
        SnackbarController.emit(SnackbarEvent.JamEnded)
    }

    private fun applySnapshot(snapshot: JamSnapshot) {
        room = snapshot
        roomReceivedAt = SystemClock.elapsedRealtime()
        _jam.value = JamState(snapshot.id, snapshot.members, connected = true)
        _history.value = snapshot.queue.take(snapshot.index)
        _queue.value = snapshot.queue.drop(snapshot.index + 1)
        syncWithRoom()
        prefetchAdjacentTracks()
    }

    private fun roomTrack(): Track? = room?.let { it.queue.getOrNull(it.index) }

    private fun isRoomTrackLoaded(): Boolean =
        roomTrack()?.id.let { it != null && it == mediaController?.currentMediaItem?.mediaId }

    /** Segundo (en ms) por el que va la sala ahora mismo. */
    private fun roomPositionMs(): Long {
        val snapshot = room ?: return 0L
        val elapsed = if (snapshot.playing) SystemClock.elapsedRealtime() - roomReceivedAt else 0L
        return (snapshot.position * 1000).toLong() + elapsed
    }

    private fun syncWithRoom() {
        val snapshot = room ?: return
        val controller = mediaController ?: return
        val track = roomTrack()
        if (track == null) {
            playbackJob?.cancel()
            controller.clearMediaItems()
            _currentTrack.value = null
            _playerState.value = PlayerState.Idle
            return
        }
        // Ya se está resolviendo: al terminar usará el último estado de la sala.
        if (playbackJob?.isActive == true && loadingId == track.id) return
        if (controller.currentMediaItem?.mediaId != track.id || _playerState.value is PlayerState.Error) {
            startTrack(track, snapshot.queue.drop(snapshot.index + 1), preserveHistory = true)
            return
        }
        _currentTrack.value = track
        alignWithRoom()
    }

    private fun alignWithRoom() {
        val snapshot = room ?: return
        val controller = mediaController ?: return
        if (!isRoomTrackLoaded()) return
        if (!snapshot.playing) controller.pause()
        val target = roomPositionMs()
        val tolerance = if (snapshot.playing) 1_500L else 500L
        if (abs(controller.currentPosition - target) > tolerance) {
            controller.seekTo(target)
            _positionMs.value = target
        }
        if (snapshot.playing) controller.play()
    }

    private fun sendToRoom(command: JamCommand) {
        val id = _jam.value?.id ?: return
        viewModelScope.launch {
            try {
                jamClient.send(id, command)
            } catch (e: CancellationException) {
                throw e
            } catch (e: JamNotFoundException) {
                endJam()
            } catch (e: Exception) {
                Log.w(TAG, "jam command failed: ${e.message}")
                SnackbarController.emit(SnackbarEvent.JamFailed)
            }
        }
    }

    /** En la sala nadie pisa la cola de los demás: la canción elegida suena a continuación. */
    private fun addToRoom(track: Track) {
        if (roomTrack()?.id == track.id) {
            SnackbarController.emit(SnackbarEvent.JamAlreadyPlaying)
            return
        }
        sendToRoom(JamCommand.Add(track, next = true))
        SnackbarController.emit(SnackbarEvent.JamAdded)
    }

    /** Agrega canciones al final de la cola, sin repetir las que ya están. */
    fun appendToQueue(tracks: List<Track>) {
        if (room != null) return
        val known = (_queue.value + listOfNotNull(_currentTrack.value) + _history.value).map { it.id }.toSet()
        val fresh = tracks.filter { it.id !in known }
        if (fresh.isEmpty()) return
        _queue.value = _queue.value + fresh
        if (_originalQueue.value.isNotEmpty()) _originalQueue.value = _originalQueue.value + fresh
    }

    private val lyricsCache = mutableMapOf<String, List<LyricLine>>()
    private var prefetchJob: Job? = null
    private var progressJob: Job? = null
    private var playbackJob: Job? = null
    private var queueFetchJob: Job? = null

    init {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture.addListener({
            try {
                mediaController = controllerFuture.get().also { setupControllerListener(it) }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to connect to PlaybackService", e)
            }
        }, ContextCompat.getMainExecutor(context))

        // Estadísticas de escucha (solo con la opción activada): cada 5 s de reproducción se suma ese tiempo
        // a la canción y, pasados 30 s (o la mitad si es muy corta), cuenta como una reproducción.
        viewModelScope.launch {
            while (true) {
                delay(STATS_TICK_MS)
                if (!analyticsEnabled.value || _playerState.value !is PlayerState.Playing) continue
                val track = _currentTrack.value ?: continue
                if (track.id != statsTrackId) {
                    statsTrackId = track.id
                    statsListenedMs = 0L
                    statsPlayCounted = false
                }
                statsListenedMs += STATS_TICK_MS
                val needed = _durationMs.value.takeIf { it > 0 }?.let { minOf(STATS_PLAY_MS, it / 2) } ?: STATS_PLAY_MS
                val countsAsPlay = !statsPlayCounted && statsListenedMs >= needed
                if (countsAsPlay) statsPlayCounted = true
                runCatching { observer.onListened(track, STATS_TICK_MS, countsAsPlay) }
            }
        }

        // Receive next/previous triggered by notification buttons or track end.
        viewModelScope.launch {
            PlaybackEventBus.events.collect { event ->
                when (event) {
                    PlaybackEvent.SkipNext -> skipToNext()
                    PlaybackEvent.SkipPrevious -> skipToPrevious()
                }
            }
        }

        viewModelScope.launch {
            QueueController.events.collect { track ->
                if (room != null) {
                    addToRoom(track)
                    return@collect
                }
                _queue.value = listOf(track) + _queue.value
                if (_originalQueue.value.isNotEmpty()) {
                    _originalQueue.value = listOf(track) + _originalQueue.value
                }
            }
        }

        restoreLastTrack()
    }

    private fun setupControllerListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            // Cubre también la notificación, el widget y los auriculares, que actúan sobre el reproductor.
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                val snapshot = room ?: return
                // Las pausas del sistema (llamada, auriculares desconectados) son solo de este teléfono.
                if (reason != Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST || !isRoomTrackLoaded()) return
                if (playWhenReady == snapshot.playing) {
                    if (playWhenReady) pendingAlign = true
                    return
                }
                sendToRoom(
                    if (playWhenReady) JamCommand.Resume(roomPositionMs() / 1000.0)
                    // Sin audio cargado (error), la posición local no sirve: vale la de la sala.
                    else JamCommand.Pause(
                        (if (controller.playbackState == Player.STATE_IDLE) roomPositionMs() else controller.currentPosition) / 1000.0
                    )
                )
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                if (room == null || reason != Player.DISCONTINUITY_REASON_SEEK || !isRoomTrackLoaded()) return
                val target = newPosition.positionMs
                // Los saltos de la propia sincronización caen donde va la sala.
                val duration = controller.duration
                if (abs(target - roomPositionMs()) <= 2_000L || (duration > 0 && target >= duration - 1_000L)) return
                sendToRoom(JamCommand.Seek(target / 1000.0))
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _repeatMode.value = repeatMode
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    if (pendingAlign) {
                        pendingAlign = false
                        alignWithRoom()
                    }
                    _playerState.value = PlayerState.Playing
                    retriedTrackId = null
                    startProgressUpdates()
                    startEndFade()
                } else {
                    endFadeJob?.cancel()
                    val isBuffering = mediaController?.playbackState ==
                            Player.STATE_BUFFERING
                    if (!isBuffering && _playerState.value is PlayerState.Playing) {
                        _playerState.value = PlayerState.Idle
                        progressJob?.cancel()
                    }
                }
                viewModelScope.launch {
                    val track = _currentTrack.value ?: return@launch
                    widgetUpdater.update(track.title, track.artist, track.albumImageUrl, isPlaying)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                Log.d(TAG, "ExoPlayer state → ${
                    when (playbackState) {
                        Player.STATE_BUFFERING -> "BUFFERING"
                        Player.STATE_READY     -> "READY"
                        Player.STATE_ENDED     -> "ENDED"
                        else                                          -> "IDLE"
                    }
                }")
                // En una sala en pausa la canción carga sin llegar a sonar: ya no está "cargando".
                if (room != null && playbackState == Player.STATE_READY && !controller.playWhenReady) {
                    _playerState.value = PlayerState.Idle
                    _positionMs.value = controller.currentPosition
                    _durationMs.value = controller.duration.takeIf { it > 0 } ?: 0L
                }
                if (playbackState == Player.STATE_ENDED) {
                    _playerState.value = PlayerState.Idle
                    progressJob?.cancel()
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e(TAG, "ExoPlayer error: ${error.errorCodeName} — ${error.message}")
                val failedId = controller.currentMediaItem?.mediaId
                failedId?.let(streamResolver::invalidate)
                _playerState.value = PlayerState.Error(error.message ?: "Playback error")
                progressJob?.cancel()
                retryFailedTrack(failedId, controller.currentPosition)
            }
        })
    }

    /**
     * Las URLs de YouTube a veces fallan la primera vez (caducadas o rechazadas) y a la segunda funcionan.
     * Se descarta la URL guardada y se vuelve a intentar una vez, desde donde iba, antes de mostrar el error.
     */
    private fun retryFailedTrack(failedId: String?, positionMs: Long) {
        val track = _currentTrack.value ?: return
        if (failedId == null || failedId != track.id || retriedTrackId == failedId) return
        if (!connectivity.isOnline.value) return
        retriedTrackId = failedId
        Log.w(TAG, "retrying $failedId once from ${positionMs}ms")
        if (room != null) {
            syncWithRoom()
        } else {
            startTrack(track, _queue.value, preserveHistory = true, startAtMs = positionMs)
        }
    }

    fun playTrack(track: Track, newQueue: List<Track>? = null, preserveHistory: Boolean = false) {
        if (room != null) addToRoom(track) else startTrack(track, newQueue, preserveHistory)
    }

    private fun startTrack(track: Track, newQueue: List<Track>?, preserveHistory: Boolean, startAtMs: Long = 0L) {
        Log.d(TAG, "playTrack: ${track.id} '${track.title}'")
        if (_currentTrack.value?.id == track.id && mediaController?.isPlaying == true) {
            Log.d(TAG, "playTrack: skipped (already playing)")
            // Misma canción sonando: solo se adopta la cola del nuevo contexto.
            if (newQueue != null) {
                _queue.value = newQueue.filter { it.id != track.id }
                _originalQueue.value = emptyList()
            }
            return
        }
        if (!preserveHistory) _history.value = emptyList()
        queueFetchJob?.cancel()
        playbackJob?.cancel()
        progressJob?.cancel()
        _currentTrack.value = track
        currentStreamUrl = null
        _syncedLyrics.value = emptyList()
        _isLoadingLyrics.value = true
        _positionMs.value = startAtMs
        _durationMs.value = 0L
        when {
            newQueue == null -> {
                _queue.value = emptyList()
                _originalQueue.value = emptyList()
            }
            _shuffleEnabled.value -> {
                _originalQueue.value = newQueue
                _queue.value = newQueue.shuffled()
            }
            else -> {
                _queue.value = newQueue
                _originalQueue.value = emptyList()
            }
        }
        viewModelScope.launch { observer.onTrackStarted(track) }
        viewModelScope.launch { widgetUpdater.update(track.title, track.artist, track.albumImageUrl, false) }
        viewModelScope.launch {
            sessionPreferences.save(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                thumbnail = track.albumImageUrl,
            )
        }
        viewModelScope.launch {
            val cached = lyricsCache.remove(track.id)
            if (cached != null) {
                _syncedLyrics.value = cached
                _isLoadingLyrics.value = false
            } else {
                _syncedLyrics.value = lyricsProvider.syncedLyrics(track.title, track.artist)
                _isLoadingLyrics.value = false
            }
        }
        if (newQueue == null) {
            _isQueueLoading.value = true
            queueFetchJob = viewModelScope.launch {
                _queue.value = upNextProvider.upNext(track)
                _isQueueLoading.value = false
                prefetchAdjacentTracks()
            }
        }
        loadingId = track.id
        playbackJob = viewModelScope.launch {
            _playerState.value = PlayerState.Loading
            val localPath = withContext(Dispatchers.IO) { library.status(track.id).first().localAudioPath }
            var cacheKey: String? = null
            val uri: String = when {
                !localPath.isNullOrEmpty() && File(localPath).exists() -> {
                    Log.d(TAG, "playTrack: ${track.id} → local file $localPath")
                    Uri.fromFile(File(localPath)).toString()
                }
                // Completa en la caché: suena sin internet y sin resolver el stream (más rápido).
                cachedAudio.isCached(track.id) -> {
                    Log.d(TAG, "playTrack: ${track.id} → audio cache")
                    cacheKey = track.id
                    OFFLINE_PLACEHOLDER_URI + track.id
                }
                !connectivity.isOnline.value -> {
                    Log.w(TAG, "playTrack: ${track.id} unavailable offline")
                    _playerState.value = PlayerState.Error("No connection")
                    SnackbarController.emit(SnackbarEvent.TrackUnavailableOffline)
                    return@launch
                }
                else -> {
                    // Si la primera resolución falla se descarta lo guardado y se intenta una vez más.
                    var failure: Throwable? = null
                    var resolved: String? = null
                    for (attempt in 1..2) {
                        runCatching { streamResolver.resolve(track.id) }
                            .onSuccess { resolved = it }
                            .onFailure {
                                failure = it
                                Log.w(TAG, "playTrack: resolve attempt $attempt failed for ${track.id}", it)
                                streamResolver.invalidate(track.id)
                            }
                        if (resolved != null || !connectivity.isOnline.value) break
                        if (attempt == 1) delay(400)
                    }
                    val streamUrl = resolved ?: run {
                        Log.e(TAG, "playTrack: resolve failed for ${track.id}", failure)
                        _playerState.value = PlayerState.Error(failure?.message ?: "Stream error")
                        if (!connectivity.isOnline.value) SnackbarController.emit(SnackbarEvent.TrackUnavailableOffline)
                        return@launch
                    }
                    Log.d(TAG, "playTrack: ${track.id} → stream $streamUrl")
                    currentStreamUrl = streamUrl
                    cacheKey = track.id
                    streamUrl
                }
            }
            val mediaItem = buildMediaItem(uri, track, cacheKey)
            beforePlayHook?.invoke(track)
            withContext(Dispatchers.Main) {
                val controller = mediaController ?: run {
                    _playerState.value = PlayerState.Error("Player not ready")
                    return@withContext
                }
                val snapshot = room
                if (snapshot != null) {
                    pendingAlign = snapshot.playing
                    // Un pequeño adelanto compensa lo que tarda en arrancar y evita un segundo salto.
                    controller.setMediaItem(mediaItem, roomPositionMs() + if (snapshot.playing) START_LEAD_MS else 0L)
                    controller.playWhenReady = snapshot.playing
                    controller.prepare()
                    fadeLevel = 1f
                    applyVolume()
                    return@withContext
                }
                controller.setMediaItem(mediaItem, startAtMs)
                controller.prepare()
                if (fadeBetweenTracks) {
                    startFadeIn()
                } else {
                    fadeInJob?.cancel()
                    fadeLevel = 1f
                    applyVolume()
                }
                controller.play()
                // PlayerState.Playing se asigna en onIsPlayingChanged cuando ExoPlayer realmente reproduce
            }
        }
        prefetchAdjacentTracks()
    }

    fun reorderQueue(from: Int, to: Int) {
        if (room != null) return
        _queue.value = _queue.value.toMutableList().apply { add(to, removeAt(from)) }
    }

    fun removeFromQueue(track: Track) {
        room?.let { snapshot ->
            val index = _queue.value.indexOf(track)
            if (index >= 0) sendToRoom(JamCommand.Remove(snapshot.index + 1 + index))
            return
        }
        _queue.value = _queue.value.filter { it.id != track.id }
        if (_originalQueue.value.isNotEmpty()) {
            _originalQueue.value = _originalQueue.value.filter { it.id != track.id }
        }
    }

    fun skipToQueueTrack(track: Track) {
        val queue = _queue.value
        val index = queue.indexOf(track)
        if (index < 0) return
        room?.let {
            sendToRoom(JamCommand.Jump(it.index + 1 + index))
            return
        }
        val skipped = queue.take(index)
        _currentTrack.value?.let { current ->
            _history.value = _history.value + current + skipped
        } ?: run {
            _history.value = _history.value + skipped
        }
        playTrack(track, newQueue = queue.drop(index + 1), preserveHistory = true)
    }

    fun toggleCoverStyle() {
        viewModelScope.launch { settings.setCoverAsBackground(!coverAsBackground.value) }
    }

    fun toggleFavorite() {
        val track = _currentTrack.value ?: return
        viewModelScope.launch { library.toggleFavorite(track) }
    }

    fun downloadCurrentTrack() {
        val track = _currentTrack.value ?: return
        if (libraryStatus.value.isDownloading || libraryStatus.value.hasLocalFile) return
        viewModelScope.launch { library.download(track, currentStreamUrl) }
    }

    fun toggleShuffle() {
        if (room != null) {
            SnackbarController.emit(SnackbarEvent.JamNotAllowed)
            return
        }
        val newValue = !_shuffleEnabled.value
        _shuffleEnabled.value = newValue
        if (newValue) {
            _originalQueue.value = _queue.value
            _queue.value = _queue.value.shuffled()
        } else {
            val remaining = _queue.value.map { it.id }.toSet()
            _queue.value = _originalQueue.value.filter { it.id in remaining }
            _originalQueue.value = emptyList()
        }
    }

    fun toggleRepeatMode() {
        if (room != null) {
            SnackbarController.emit(SnackbarEvent.JamNotAllowed)
            return
        }
        val next = if (_repeatMode.value == Player.REPEAT_MODE_OFF)
            Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _repeatMode.value = next
        mediaController?.repeatMode = next
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        when {
            controller.isPlaying -> controller.pause()
            controller.playbackState == Player.STATE_READY ||
            controller.playbackState == Player.STATE_BUFFERING -> controller.play()
            else -> loadAndPlay()
        }
    }

    private fun loadAndPlay() {
        if (room != null) return syncWithRoom()
        val track = _currentTrack.value ?: return
        playTrack(track, newQueue = _queue.value.takeIf { it.isNotEmpty() })
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _positionMs.value = positionMs
    }

    fun skipToNext() {
        room?.let { snapshot ->
            // El final de una canción que la sala ya dejó atrás no cuenta.
            if (mediaController?.playbackState == Player.STATE_ENDED && !isRoomTrackLoaded()) return
            sendToRoom(
                if (snapshot.index < snapshot.queue.lastIndex) JamCommand.Jump(snapshot.index + 1, from = snapshot.index)
                else JamCommand.Pause(0.0)
            )
            return
        }
        val queue = _queue.value
        Log.d(TAG, "skipToNext: queue size=${queue.size}")
        if (queue.isEmpty()) {
            Log.d(TAG, "skipToNext: queue exhausted → Idle")
            mediaController?.stop()
            progressJob?.cancel()
            _playerState.value = PlayerState.Idle
            return
        }
        _currentTrack.value?.let { _history.value = _history.value + it }
        val next = queue.first()
        Log.d(TAG, "skipToNext: playing next → ${next.id} '${next.title}'")
        playTrack(next, newQueue = queue.drop(1), preserveHistory = true)
    }

    fun skipToPrevious(force: Boolean = false) {
        if (!force && _positionMs.value > 3_000L) {
            seekTo(0)
            return
        }
        room?.let {
            if (it.index > 0) sendToRoom(JamCommand.Jump(it.index - 1)) else seekTo(0)
            return
        }
        val history = _history.value
        if (history.isEmpty()) {
            seekTo(0)
            return
        }
        val previous = history.last()
        val newQueue = _currentTrack.value?.let { listOf(it) + _queue.value } ?: _queue.value
        _history.value = history.dropLast(1)
        playTrack(previous, newQueue = newQueue, preserveHistory = true)
    }

    private fun buildMediaItem(uri: String, track: Track, cacheKey: String? = null): MediaItem =
        MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(uri)
            .apply { cacheKey?.let { setCustomCacheKey(it) } }
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setArtworkUri(track.albumImageUrl?.toUri())
                    .build()
            )
            .build()

    private fun restoreLastTrack() {
        viewModelScope.launch {
            val last = sessionPreferences.lastTrack.firstOrNull() ?: return@launch
            if (_currentTrack.value != null) return@launch
            val restored = Track(
                id = last.trackId,
                title = last.title,
                artist = last.artist,
                albumImageUrl = last.thumbnail,
                previewUrl = null,
                durationText = ""
            )
            _currentTrack.value = restored
            loadRestoredExtras(restored)
        }
    }

    /** La canción restaurada aún no suena, pero su letra y "A continuación" deben verse ya. */
    private fun loadRestoredExtras(track: Track) {
        _isLoadingLyrics.value = true
        viewModelScope.launch {
            val lines = lyricsProvider.syncedLyrics(track.title, track.artist)
            if (_currentTrack.value?.id == track.id) _syncedLyrics.value = lines
            _isLoadingLyrics.value = false
        }
        _isQueueLoading.value = true
        queueFetchJob = viewModelScope.launch {
            val upNext = upNextProvider.upNext(track)
            if (_currentTrack.value?.id == track.id && _queue.value.isEmpty()) _queue.value = upNext
            _isQueueLoading.value = false
        }
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                _positionMs.value = mediaController?.currentPosition ?: 0L
                _durationMs.value = mediaController?.duration?.takeIf { it > 0 } ?: 0L
                delay(500)
            }
        }
    }

    private fun prefetchAdjacentTracks() {
        prefetchJob?.cancel()
        val adjacent = buildList {
            addAll(_queue.value.take(2))
            _history.value.lastOrNull()?.let { add(it) }
        }
        if (adjacent.isEmpty()) return
        prefetchJob = viewModelScope.launch {
            for (track in adjacent) {
                launch {
                    Log.d(TAG, "prefetch: warming stream for ${track.id}")
                    streamResolver.prefetch(track.id)
                }
                if (!lyricsCache.containsKey(track.id)) {
                    launch {
                        Log.d(TAG, "prefetch: lyrics for ${track.id}")
                        lyricsCache[track.id] = lyricsProvider.syncedLyrics(track.title, track.artist)
                    }
                }
            }
        }
    }

    override fun onCleared() {
        playbackJob?.cancel()
        progressJob?.cancel()
        prefetchJob?.cancel()
        queueFetchJob?.cancel()
        MediaController.releaseFuture(controllerFuture)
        super.onCleared()
    }

    companion object {
        private const val TAG = "PlaybackViewModel"
        private val JAM_ID = Regex("[a-z0-9]{4,12}")
        /** Volumen de la música mientras habla el DJ. */
        private const val DUCKED_VOLUME = 0.2f
        /** Fundidos entre canciones con el DJ activo. */
        private const val FADE_OUT_MS = 3_000L
        private const val FADE_IN_MS = 1_500L
        private const val FADE_STEP_MS = 50L
        private const val START_LEAD_MS = 700L
        private const val STATS_TICK_MS = 5_000L
        private const val STATS_PLAY_MS = 30_000L
        private const val C_TIME_UNSET = Long.MIN_VALUE + 1
        // URI sin uso real: con la canción completa en caché, ExoPlayer la sirve por su clave y no toca la red.
        private const val OFFLINE_PLACEHOLDER_URI = "https://offline.vint.invalid/"
    }
}

data class PlayingFrom(val name: String, val route: String? = null)

data class JamState(val id: String, val members: Int = 0, val connected: Boolean = false)

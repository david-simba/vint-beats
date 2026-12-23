package com.davidsimba.vintbeats.feature.player.ui

import com.davidsimba.vintbeats.core.model.LyricLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.player.R

/**
 * Lo que un diseño del reproductor necesita para dibujarse. Los diseños no conocen el ViewModel:
 * leen esto y avisan de lo que el usuario toca mediante [PlayerActions].
 */
@Immutable
data class PlayerUiState(
    val currentTrack: Track?,
    val nextTrack: Track?,
    val previousTrack: Track?,
    val isPlaying: Boolean,
    val isLoading: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val syncedLyrics: List<LyricLine>,
    val isLoadingLyrics: Boolean,
    val queue: List<Track>,
    val isQueueLoading: Boolean,
    /** Dentro de una sala no se puede reordenar la cola. */
    val canReorderQueue: Boolean,
    val isFavorite: Boolean,
    val isDownloading: Boolean,
    val hasLocalFile: Boolean,
    val repeatMode: Int,
    val shuffleEnabled: Boolean,
    val coverAsBackground: Boolean,
    /** Texto de la barra superior: la sala o desde dónde se reproduce. */
    val topBarName: String?,
    val inJam: Boolean,
)

/** Todo lo que se puede hacer desde el reproductor, sin saber quién lo hace. */
class PlayerActions(
    val onBack: () -> Unit,
    val onOpenOptions: () -> Unit,
    val onTopBarClick: (() -> Unit)?,
    val onToggleFavorite: () -> Unit,
    val onSeek: (Long) -> Unit,
    val onTogglePlayPause: () -> Unit,
    val onSkipPrevious: () -> Unit,
    val onSkipNext: () -> Unit,
    /** Deslizar hacia atrás: vuelve a la anterior aunque la canción lleve unos segundos. */
    val onForceSkipPrevious: () -> Unit,
    val onToggleRepeat: () -> Unit,
    val onToggleShuffle: () -> Unit,
    val onQueueTrackClick: (Track) -> Unit,
    val onReorderQueue: (from: Int, to: Int) -> Unit,
    val onRemoveFromQueue: (Track) -> Unit,
    val onArtistClick: (Track) -> Unit,
)

@Composable
fun rememberPlayerUiState(viewModel: PlaybackViewModel): PlayerUiState {
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val hasLocalFile by viewModel.hasLocalFile.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
    val syncedLyrics by viewModel.syncedLyrics.collectAsStateWithLifecycle()
    val isLoadingLyrics by viewModel.isLoadingLyrics.collectAsStateWithLifecycle()
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val isQueueLoading by viewModel.isQueueLoading.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val playingFrom by viewModel.playingFrom.collectAsStateWithLifecycle()
    val jam by viewModel.jam.collectAsStateWithLifecycle()
    val coverAsBackground by viewModel.coverAsBackground.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val isDownloading by viewModel.isDownloading.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsStateWithLifecycle()

    // En una sala, la barra superior la anuncia.
    val topBarName = jam?.let { stringResource(R.string.jam_top_bar, it.members.coerceAtLeast(1)) } ?: playingFrom?.name

    return PlayerUiState(
        currentTrack = currentTrack,
        nextTrack = queue.firstOrNull(),
        previousTrack = history.lastOrNull(),
        isPlaying = playerState is PlayerState.Playing,
        isLoading = playerState is PlayerState.Loading,
        positionMs = positionMs,
        durationMs = durationMs,
        syncedLyrics = syncedLyrics,
        isLoadingLyrics = isLoadingLyrics,
        queue = queue,
        isQueueLoading = isQueueLoading,
        canReorderQueue = jam == null,
        isFavorite = isFavorite,
        isDownloading = isDownloading,
        hasLocalFile = hasLocalFile,
        repeatMode = repeatMode,
        shuffleEnabled = shuffleEnabled,
        coverAsBackground = coverAsBackground,
        topBarName = topBarName,
        inJam = jam != null,
    )
}

@Composable
fun rememberPlayerActions(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenOptions: () -> Unit,
    onTopBarClick: (() -> Unit)?,
    onArtistClick: (Track) -> Unit,
): PlayerActions = remember(viewModel, onBack, onOpenOptions, onTopBarClick, onArtistClick) {
    PlayerActions(
        onBack = onBack,
        onOpenOptions = onOpenOptions,
        onTopBarClick = onTopBarClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onSeek = viewModel::seekTo,
        onTogglePlayPause = viewModel::togglePlayPause,
        onSkipPrevious = { viewModel.skipToPrevious() },
        onSkipNext = viewModel::skipToNext,
        onForceSkipPrevious = { viewModel.skipToPrevious(force = true) },
        onToggleRepeat = viewModel::toggleRepeatMode,
        onToggleShuffle = viewModel::toggleShuffle,
        onQueueTrackClick = viewModel::skipToQueueTrack,
        onReorderQueue = viewModel::reorderQueue,
        onRemoveFromQueue = viewModel::removeFromQueue,
        onArtistClick = onArtistClick,
    )
}

package com.davidsimba.vintbeats.feature.player.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.util.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.abs
import com.davidsimba.vintbeats.core.designsystem.R as DsR

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.feature.player.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheetMenuItem
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheet
import kotlinx.coroutines.launch
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerBackground
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerCover
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerControls
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerQueueCard
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerStickyBar
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerStickyBarHeight
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerTopBar
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerTrackInfo
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerLyricsCard
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerLyricsScreen
import com.davidsimba.vintbeats.core.model.Track
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.davidsimba.vintbeats.core.designsystem.components.layout.EqualizerBars
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberPaletteColor
import com.davidsimba.vintbeats.core.designsystem.theme.VintageRedLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    onArtistSelected: (browseId: String) -> Unit,
    onAddToPlaylist: (Track) -> Unit = {},
    onPlayingFromClick: (() -> Unit)? = null,
    viewModel: PlaybackViewModel,
    onOpenJam: () -> Unit = {},
) {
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
    // En una sala, la barra superior la anuncia y abre sus opciones.
    val topBarName = jam?.let { stringResource(R.string.jam_top_bar, it.members.coerceAtLeast(1)) } ?: playingFrom?.name
    val topBarClick = if (jam != null) onOpenJam else onPlayingFromClick

    var showOptionsSheet by remember { mutableStateOf(false) }
    var showLyricsScreen by remember { mutableStateOf(false) }
    val showEqualizer by viewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val coverAsBackground by viewModel.coverAsBackground.collectAsStateWithLifecycle()

    BackHandler(enabled = showLyricsScreen) { showLyricsScreen = false }
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    var componentWidth by remember { mutableFloatStateOf(0f) }

    val isDownloading by viewModel.isDownloading.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsStateWithLifecycle()
    val isPlaying = playerState is PlayerState.Playing
    val isLoading = playerState is PlayerState.Loading

    val trackForCard: Track? = currentTrack

    val nextTrack = queue.firstOrNull()
    val previousTrack = history.lastOrNull()

    val paletteColor = rememberPaletteColor(trackForCard?.albumImageUrl)
    // Tarjetas (Letra, A continuación): blanco al 8% sobre el fondo del reproductor.
    val cardBgColor = remember(paletteColor) { Color.White.copy(alpha = 0.08f).compositeOver(paletteColor) }

    // Fondo de la letra: el de la portada, oscurecido si hace falta para que el texto blanco cumpla 4.5:1.
    val lyricsBackground = remember(cardBgColor) {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(cardBgColor.toArgb(), hsl)
        var color = cardBgColor
        while (ColorUtils.calculateContrast(Color.White.toArgb(), color.toArgb()) < 4.5 && hsl[2] > 0.05f) {
            hsl[2] -= 0.02f
            color = Color(ColorUtils.HSLToColor(hsl))
        }
        color
    }

    val currentLyricIndex by remember(syncedLyrics) {
        derivedStateOf {
            if (syncedLyrics.isEmpty()) -1
            else syncedLyrics.indexOfLast { it.timeMs <= positionMs }
        }
    }

    val outerScrollState = rememberScrollState()

    // Portada cuadrada: crece hasta ser un header de ancho completo mientras se hace scroll; después sube con el contenido.
    val density = LocalDensity.current
    var coverX by remember { mutableFloatStateOf(0f) }
    var coverY0 by remember { mutableFloatStateOf(0f) } // posición con el scroll en 0
    var coverSide by remember { mutableFloatStateOf(0f) }
    // Distancia de scroll que dura el crecimiento; si el recorrido es corto, se usa todo.
    var rootHeight by remember { mutableFloatStateOf(0f) }
    var lyricsBlockPx by remember { mutableFloatStateOf(0f) }
    var groupPx by remember { mutableFloatStateOf(0f) }
    var infoPx by remember { mutableFloatStateOf(0f) }
    // Posición (en el contenido con scroll) de las tarjetas, para saltar a ellas desde los botones.
    var lyricsTopPx by remember { mutableFloatStateOf(0f) }
    var queueTopPx by remember { mutableFloatStateOf(0f) }
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val sectionMarginPx = with(density) { (16.dp + PlayerStickyBarHeight).toPx() }
    var controlsBottomPx by remember { mutableFloatStateOf(Float.MAX_VALUE) }
    val stickyBarVisible by remember {
        derivedStateOf { outerScrollState.value >= controlsBottomPx - statusTopPx - with(density) { PlayerStickyBarHeight.toPx() } }
    }
    val scrollToSection: (Float) -> Unit = { contentTop ->
        scope.launch {
            outerScrollState.animateScrollTo(
                (contentTop - statusTopPx - sectionMarginPx).roundToInt().coerceAtLeast(0),
                tween(400),
            )
        }
    }
    // Recorrido hasta que la portada es header y el reproductor queda debajo de ella.
    // Solo el título/artista sube sobre la imagen; progreso y controles quedan justo debajo de ella.
    val growDistance: () -> Float = { maxOf(rootHeight - componentWidth - (groupPx - infoPx), 1f) }
    val growEnd: () -> Float = { minOf(growDistance(), outerScrollState.maxValue.toFloat()) }
    val growProgress: () -> Float = {
        val end = growEnd()
        if (end <= 1f) 0f else (outerScrollState.value / end).coerceIn(0f, 1f)
    }

    // Al soltar el scroll se fija en una etapa: cuadrada, portada como header o barra fija con la letra debajo.
    LaunchedEffect(outerScrollState, coverAsBackground) {
        var gestureStart = outerScrollState.value
        snapshotFlow { outerScrollState.isScrollInProgress }
            .collect { inProgress ->
                if (inProgress) {
                    gestureStart = outerScrollState.value
                    return@collect
                }
                val value = outerScrollState.value
                val grow = growEnd()
                // 24dp extra: la tarjeta de letra queda un poco más arriba, más cerca de la barra.
                val stickyStart = (controlsBottomPx - statusTopPx - with(density) { (PlayerStickyBarHeight - 24.dp).toPx() })
                    .coerceAtMost(outerScrollState.maxValue.toFloat())
                val stages = buildList {
                    add(0f)
                    if (!coverAsBackground && grow > 1f) add(grow)
                    if (stickyStart > last() + 1f) add(stickyStart)
                }
                val hi = stages.firstOrNull { it > value }
                val lo = stages.lastOrNull { it <= value }
                if (hi != null && lo != null && value > lo) {
                    // Un gesto hacia abajo avanza a la siguiente etapa con poco recorrido; hacia arriba, retrocede igual.
                    val span = hi - lo
                    val target = if (value >= gestureStart) {
                        if (value - lo > span * 0.1f) hi else lo
                    } else {
                        if (hi - value > span * 0.1f) lo else hi
                    }
                    try {
                        outerScrollState.animateScrollTo(
                            target.roundToInt(),
                            tween(250),
                        )
                    } catch (e: CancellationException) {
                        // Un gesto del usuario interrumpió la animación: solo se cancela ese salto, no el efecto.
                        currentCoroutineContext().ensureActive()
                    }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paletteColor)
            .onSizeChanged {
                componentWidth = it.width.toFloat()
                rootHeight = it.height.toFloat()
            }
            .playerSwipeGesture(
                offsetX = offsetX,
                componentWidth = componentWidth,
                hasNext = nextTrack != null,
                hasPrevious = previousTrack != null,
                enabled = !showLyricsScreen,
                scope = scope,
                onSkipNext = viewModel::skipToNext,
                onSkipPrevious = { viewModel.skipToPrevious(force = true) },
            )
    ) {
        if (!coverAsBackground && coverSide > 0f) {
            PlayerCover(
                currentImageUrl = trackForCard?.albumImageUrl,
                nextImageUrl = nextTrack?.albumImageUrl,
                previousImageUrl = previousTrack?.albumImageUrl,
                offsetX = offsetX.value,
                componentWidth = componentWidth,
                shape = RectangleShape,
                elevated = false,
                modifier = Modifier
                    .size(with(density) { coverSide.toDp() })
                    .graphicsLayer {
                        val f = growProgress()
                        val size = lerp(coverSide, componentWidth, f)
                        val scale = size / coverSide
                        // Pasado el crecimiento, la portada sube con el resto del contenido.
                        val extraScroll = maxOf(0f, outerScrollState.value - growEnd())
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = scale
                        scaleY = scale
                        translationX = lerp(coverX, 0f, f)
                        translationY = lerp(coverY0, 0f, f) - extraScroll
                        // Esquinas: 12dp en reposo, rectas en el header (en coordenadas locales).
                        shape = RoundedCornerShape(lerp(12.dp.toPx(), 0f, f))
                        clip = true
                    }
            )
            // Degradado al final de la imagen, que aparece al crecer, para fundirla con el fondo.
            val fadeHeightPx = componentWidth * 0.55f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(with(density) { fadeHeightPx.toDp() })
                    .graphicsLayer {
                        val f = growProgress()
                        val bottom = lerp(coverY0 + coverSide, componentWidth, f)
                        translationY = bottom - fadeHeightPx - maxOf(0f, outerScrollState.value - growEnd())
                        alpha = f
                    }
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to paletteColor.copy(alpha = 0.55f),
                            0.8f to paletteColor.copy(alpha = 0.92f),
                            1f to paletteColor,
                        )
                    )
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(outerScrollState)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(screenHeight)
                ) {
                    if (coverAsBackground) {
                        PlayerBackground(
                            currentImageUrl = trackForCard?.albumImageUrl,
                            nextImageUrl = nextTrack?.albumImageUrl,
                            previousImageUrl = previousTrack?.albumImageUrl,
                            offsetX = offsetX.value,
                            componentWidth = componentWidth,
                            backgroundColor = paletteColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.graphicsLayer { alpha = if (coverAsBackground) 1f else 0f }) {
                            PlayerTopBar(
                                onBack = onBack,
                                onMoreOptions = { showOptionsSheet = true },
                                playingFromName = topBarName,
                                onPlayingFromClick = topBarClick
                            )
                        }

                        if (coverAsBackground) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Spacer(
                                    Modifier
                                        .size(minOf(maxWidth, maxHeight))
                                        .onGloballyPositioned { coords ->
                                            val pos = coords.positionInRoot()
                                            val y0 = pos.y + outerScrollState.value
                                            if (abs(coverX - pos.x) > 1f) coverX = pos.x
                                            if (abs(coverY0 - y0) > 1f) coverY0 = y0
                                            if (abs(coverSide - coords.size.width) > 1f) coverSide = coords.size.width.toFloat()
                                        }
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onSizeChanged { groupPx = it.height.toFloat() },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            trackForCard?.let {
                                Box(Modifier.onSizeChanged { infoPx = it.height.toFloat() }) {
                                PlayerTrackInfo(
                                    title = it.title,
                                    artist = it.artist,
                                    isFavorite = isFavorite,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onLyricsClick = { scrollToSection(lyricsTopPx) },
                                    onQueueClick = { scrollToSection(queueTopPx) },
                                    onArtistClick = {
                                        scope.launch { viewModel.resolveArtistId(it)?.let(onArtistSelected) }
                                    }
                                )
                                }
                            }

                            AnimatedVisibility(
                                visible = showEqualizer,
                                enter = fadeIn(tween(300)),
                                exit = fadeOut(tween(300))
                            ) {
                                Spacer(Modifier.height(12.dp))
                                EqualizerBars(
                                    isPlaying = isPlaying,
                                    barCount = 16,
                                    color = VintageRedLight.copy(alpha = 0.8f),
                                    maxHeight = 18.dp,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }

                            PlayerControls(
                                isPlaying = isPlaying,
                                isLoading = isLoading,
                                positionMs = positionMs,
                                durationMs = durationMs,
                                backgroundColor = paletteColor,
                                repeatMode = repeatMode,
                                shuffleEnabled = shuffleEnabled,
                                onSeek = viewModel::seekTo,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSkipPrevious = viewModel::skipToPrevious,
                                onSkipNext = viewModel::skipToNext,
                                onToggleRepeat = viewModel::toggleRepeatMode,
                                onToggleShuffle = viewModel::toggleShuffle,
                                modifier = Modifier
                                    .onGloballyPositioned {
                                        controlsBottomPx = it.positionInRoot().y + outerScrollState.value + it.size.height
                                    }
                                    .padding(horizontal = 24.dp)
                            )

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(paletteColor)
                        .onSizeChanged { lyricsBlockPx = it.height.toFloat() }
                        .padding(horizontal = 16.dp)
                ) {
                    PlayerLyricsCard(
                        lines = syncedLyrics,
                        isLoading = isLoadingLyrics,
                        currentIndex = currentLyricIndex,
                        cardBgColor = cardBgColor,
                        onExpand = { showLyricsScreen = true },
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .onGloballyPositioned { lyricsTopPx = it.positionInRoot().y + outerScrollState.value }
                    )
                    PlayerQueueCard(
                        queue = queue,
                        isQueueLoading = isQueueLoading,
                        backgroundColor = cardBgColor,
                        onTrackClick = viewModel::skipToQueueTrack,
                        onReorder = viewModel::reorderQueue,
                        canReorder = jam == null,
                        onRemove = viewModel::removeFromQueue,
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .onGloballyPositioned { queueTopPx = it.positionInRoot().y + outerScrollState.value }
                    )
                    // Abajo: 40dp más la barra de gestos.
                    Spacer(Modifier.height(40.dp + with(density) { navBottomPx.toDp() }))
                }
                if (!coverAsBackground) {
                    // Completa el recorrido para que el scroll termine con las letras pegadas bajo la portada.
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .height(with(density) { (growDistance() - lyricsBlockPx).coerceAtLeast(0f).toDp() })
                    )
                }
            }
        }

        if (!coverAsBackground) {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .graphicsLayer { translationY = -maxOf(0f, outerScrollState.value - growEnd()) }
            ) {
                PlayerTopBar(
                    onBack = onBack,
                    onMoreOptions = { showOptionsSheet = true },
                    playingFromName = topBarName,
                    onPlayingFromClick = topBarClick
                )
            }
        }

        AnimatedVisibility(
            visible = stickyBarVisible && trackForCard != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 2 },
        ) {
            trackForCard?.let { track ->
                PlayerStickyBar(
                    coverUrl = track.albumImageUrl,
                    title = track.title,
                    artist = track.artist,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    backgroundColor = paletteColor,
                    onClick = { scope.launch { outerScrollState.animateScrollTo(0, tween(400)) } },
                    onTogglePlayPause = viewModel::togglePlayPause,
                )
            }
        }

        AnimatedVisibility(
            visible = showLyricsScreen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            PlayerLyricsScreen(
                lines = syncedLyrics,
                isLoading = isLoadingLyrics,
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                currentIndex = currentLyricIndex,
                track = trackForCard,
                backgroundColor = lyricsBackground,
                onClose = { showLyricsScreen = false },
                onMoreOptions = { showOptionsSheet = true },
                onSeek = viewModel::seekTo,
                onTogglePlayPause = viewModel::togglePlayPause,
                onToggleFavorite = viewModel::toggleFavorite,
                onSkipPrevious = viewModel::skipToPrevious,
                onSkipNext = viewModel::skipToNext,
                onOpenQueue = {
                    showLyricsScreen = false
                    scrollToSection(queueTopPx)
                },
            )
        }

        if (showOptionsSheet) {
            BottomSheet(
                onDismiss = { showOptionsSheet = false },
                sheetState = sheetState
            ) {
                if (!hasLocalFile) {
                    BottomSheetMenuItem(
                        label = stringResource(
                            if (isDownloading) DsR.string.player_option_downloading
                            else DsR.string.player_option_download
                        ),
                        icon = Icons.Rounded.Download,
                        enabled = !isDownloading,
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                showOptionsSheet = false
                                viewModel.downloadCurrentTrack()
                            }
                        }
                    )
                }
                BottomSheetMenuItem(
                    label = stringResource(
                        if (isFavorite) DsR.string.action_remove_favorite else DsR.string.action_add_favorite
                    ),
                    icon = if (isFavorite) Icons.Rounded.HeartBroken else Icons.Rounded.FavoriteBorder,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            viewModel.toggleFavorite()
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(R.string.jam_title),
                    icon = Icons.Rounded.Group,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            onOpenJam()
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(DsR.string.action_add_to_playlist),
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    enabled = trackForCard != null,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            trackForCard?.let(onAddToPlaylist)
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(
                        if (coverAsBackground) R.string.player_option_cover_square
                        else R.string.player_option_cover_background
                    ),
                    icon = if (coverAsBackground) Icons.Rounded.CropSquare else Icons.Rounded.Image,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            viewModel.toggleCoverStyle()
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(
                        if (showEqualizer) R.string.player_option_equalizer_hide
                        else R.string.player_option_equalizer_show
                    ),
                    icon = Icons.Rounded.Equalizer,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            viewModel.toggleEqualizer()
                        }
                    }
                )
            }
        }
    }

}

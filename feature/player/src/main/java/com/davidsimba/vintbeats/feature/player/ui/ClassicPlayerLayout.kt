package com.davidsimba.vintbeats.feature.player.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.core.graphics.ColorUtils
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberPaletteColor
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerBackground
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerControls
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerCover
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerLyricsCard
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerLyricsScreen
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerQueueCard
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerStickyBar
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerStickyBarHeight
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerTopBar
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerTrackInfo
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * Diseño clásico del reproductor: portada cuadrada que crece al hacer scroll, controles, letra y cola debajo,
 * barra fija y gestos para cambiar de canción. Solo dibuja: el estado llega en [state] y lo que se toca sale por [actions].
 */
@Composable
fun ClassicPlayerLayout(
    state: PlayerUiState,
    actions: PlayerActions,
) {
    var showLyricsScreen by remember { mutableStateOf(false) }
    BackHandler(enabled = showLyricsScreen) { showLyricsScreen = false }
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var componentWidth by remember { mutableFloatStateOf(0f) }

    val trackForCard = state.currentTrack
    val nextTrack = state.nextTrack
    val previousTrack = state.previousTrack
    val positionMs = state.positionMs
    val durationMs = state.durationMs
    val syncedLyrics = state.syncedLyrics
    val isLoadingLyrics = state.isLoadingLyrics
    val queue = state.queue
    val isQueueLoading = state.isQueueLoading
    val isFavorite = state.isFavorite
    val repeatMode = state.repeatMode
    val shuffleEnabled = state.shuffleEnabled
    val isPlaying = state.isPlaying
    val isLoading = state.isLoading
    val coverAsBackground = state.coverAsBackground
    val topBarName = state.topBarName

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

    // positionMs es un valor, no un estado: tiene que ser una clave para que el índice siga a la reproducción.
    val currentLyricIndex = remember(syncedLyrics, positionMs) {
        if (syncedLyrics.isEmpty()) -1
        else syncedLyrics.indexOfLast { it.timeMs <= positionMs }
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
                onSkipNext = actions.onSkipNext,
                onSkipPrevious = actions.onForceSkipPrevious,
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
                        shape = RoundedCornerShape(lerp(Radius.md.toPx(), 0f, f))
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
                                onBack = actions.onBack,
                                onMoreOptions = actions.onOpenOptions,
                                playingFromName = topBarName,
                                onPlayingFromClick = actions.onTopBarClick
                            )
                        }

                        if (coverAsBackground) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.xxl, vertical = Spacing.md),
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
                                    onToggleFavorite = actions.onToggleFavorite,
                                    onLyricsClick = { scrollToSection(lyricsTopPx) },
                                    onQueueClick = { scrollToSection(queueTopPx) },
                                    onArtistClick = { actions.onArtistClick(it) }
                                )
                                }
                            }

                            PlayerControls(
                                isPlaying = isPlaying,
                                isLoading = isLoading,
                                positionMs = positionMs,
                                durationMs = durationMs,
                                backgroundColor = paletteColor,
                                repeatMode = repeatMode,
                                shuffleEnabled = shuffleEnabled,
                                onSeek = actions.onSeek,
                                onTogglePlayPause = actions.onTogglePlayPause,
                                onSkipPrevious = actions.onSkipPrevious,
                                onSkipNext = actions.onSkipNext,
                                onToggleRepeat = actions.onToggleRepeat,
                                onToggleShuffle = actions.onToggleShuffle,
                                modifier = Modifier
                                    .onGloballyPositioned {
                                        controlsBottomPx = it.positionInRoot().y + outerScrollState.value + it.size.height
                                    }
                                    .padding(horizontal = Spacing.xxl)
                            )

                            Spacer(Modifier.height(Spacing.xxxl))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(paletteColor)
                        .onSizeChanged { lyricsBlockPx = it.height.toFloat() }
                        .padding(horizontal = Spacing.lg)
                ) {
                    PlayerLyricsCard(
                        lines = syncedLyrics,
                        isLoading = isLoadingLyrics,
                        currentIndex = currentLyricIndex,
                        cardBgColor = cardBgColor,
                        onExpand = { showLyricsScreen = true },
                        modifier = Modifier
                            .padding(top = Spacing.lg)
                            .onGloballyPositioned { lyricsTopPx = it.positionInRoot().y + outerScrollState.value }
                    )
                    PlayerQueueCard(
                        queue = queue,
                        isQueueLoading = isQueueLoading,
                        backgroundColor = cardBgColor,
                        onTrackClick = actions.onQueueTrackClick,
                        onReorder = actions.onReorderQueue,
                        canReorder = state.canReorderQueue,
                        onRemove = actions.onRemoveFromQueue,
                        modifier = Modifier
                            .padding(top = Spacing.lg)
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
                    onBack = actions.onBack,
                    onMoreOptions = actions.onOpenOptions,
                    playingFromName = topBarName,
                    onPlayingFromClick = actions.onTopBarClick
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
                    onTogglePlayPause = actions.onTogglePlayPause,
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
                onMoreOptions = actions.onOpenOptions,
                onSeek = actions.onSeek,
                onTogglePlayPause = actions.onTogglePlayPause,
                onToggleFavorite = actions.onToggleFavorite,
                onSkipPrevious = actions.onSkipPrevious,
                onSkipNext = actions.onSkipNext,
                onOpenQueue = {
                    showLyricsScreen = false
                    scrollToSection(queueTopPx)
                },
            )
        }
    }
}

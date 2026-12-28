package com.davidsimba.vintbeats.feature.player.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheet
import com.davidsimba.vintbeats.core.designsystem.theme.HexagonShape
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.feature.player.R
import com.davidsimba.vintbeats.feature.player.ui.components.LyricsProgressBar
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerCover
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerLyricsScreen
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerQueueCard
import com.davidsimba.vintbeats.feature.player.ui.components.PlayerTopBar
import com.davidsimba.vintbeats.feature.player.ui.components.formatTime

private val CoverShape = CutCornerShape(topStart = 0.dp, topEnd = 28.dp, bottomEnd = 0.dp, bottomStart = 28.dp)
private val ChipShape = CutCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 0.dp, bottomStart = 12.dp)

/**
 * Diseño Futuristic del reproductor: una sola pantalla sin scroll, con rejilla de fondo, portada de esquinas cortadas
 * con borde encendido, título en mayúsculas con brillo y botón de play hexagonal. La letra y la cola se abren aparte.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuturisticPlayerLayout(
    state: PlayerUiState,
    actions: PlayerActions,
) {
    val colors = VintTheme.colors
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var width by remember { mutableFloatStateOf(0f) }
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    BackHandler(enabled = showLyrics) { showLyrics = false }

    val currentIndex = if (state.syncedLyrics.isEmpty()) -1 else state.syncedLyrics.indexOfLast { it.timeMs <= state.positionMs }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.page)
            .drawBehind {
                // Rejilla de fondo: líneas finas con el acento muy tenue.
                val step = 44.dp.toPx()
                val line = colors.accent.copy(alpha = 0.07f)
                var x = 0f
                while (x < size.width) {
                    drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            .onSizeChanged { width = it.width.toFloat() }
            .playerSwipeGesture(
                offsetX = offsetX,
                componentWidth = width,
                hasNext = state.nextTrack != null,
                hasPrevious = state.previousTrack != null,
                enabled = !showLyrics,
                scope = scope,
                onSkipNext = actions.onSkipNext,
                onSkipPrevious = actions.onForceSkipPrevious,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            PlayerTopBar(
                onBack = actions.onBack,
                onMoreOptions = actions.onOpenOptions,
                playingFromName = state.topBarName,
                onPlayingFromClick = actions.onTopBarClick,
            )
            Spacer(Modifier.weight(1f))

            PlayerCover(
                currentImageUrl = state.currentTrack?.albumImageUrl,
                nextImageUrl = state.nextTrack?.albumImageUrl,
                previousImageUrl = state.previousTrack?.albumImageUrl,
                offsetX = offsetX.value,
                componentWidth = width,
                shape = CoverShape,
                elevated = false,
                modifier = Modifier
                    .padding(horizontal = Spacing.xxl)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .border(1.5.dp, colors.accent, CoverShape),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xxl, vertical = Spacing.xl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = (state.currentTrack?.title ?: "").uppercase(),
                        color = colors.ink,
                        fontFamily = VintTheme.displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = TextSize.xl,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(shadow = Shadow(colors.accent.copy(alpha = 0.55f), blurRadius = 24f)),
                    )
                    Text(
                        text = state.currentTrack?.artist.orEmpty(),
                        color = colors.muted,
                        fontSize = TextSize.md,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(top = Spacing.xs)
                            .clickable { state.currentTrack?.let(actions.onArtistClick) },
                    )
                }
                IconButton(onClick = actions.onToggleFavorite) {
                    Icon(
                        imageVector = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (state.isFavorite) colors.accent else colors.ink,
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = Spacing.xxl)) {
                LyricsProgressBar(
                    positionMs = if (state.isLoading) 0L else state.positionMs,
                    durationMs = if (state.isLoading) 0L else state.durationMs,
                    onSeek = actions.onSeek,
                    color = colors.accent,
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (state.isLoading) "--:--" else formatTime(state.positionMs),
                        color = colors.muted,
                        fontSize = TextSize.sm,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (state.isLoading) "--:--" else formatTime(state.durationMs),
                        color = colors.muted,
                        fontSize = TextSize.sm,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xxl, vertical = Spacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ControlIcon(
                    icon = Icons.Rounded.Shuffle,
                    description = stringResource(R.string.player_shuffle),
                    tint = if (state.shuffleEnabled) colors.accent else colors.muted,
                    onClick = actions.onToggleShuffle,
                )
                ControlIcon(
                    icon = Icons.Rounded.SkipPrevious,
                    description = stringResource(R.string.lyrics_previous),
                    tint = colors.ink,
                    size = 36.dp,
                    onClick = actions.onSkipPrevious,
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .shadow(18.dp, HexagonShape, ambientColor = colors.accent, spotColor = colors.accent)
                        .clip(HexagonShape)
                        .background(colors.accent)
                        .clickable(role = Role.Button, onClick = actions.onTogglePlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (state.isPlaying) R.string.lyrics_pause else R.string.lyrics_play),
                        tint = colors.onAccent,
                        modifier = Modifier.size(40.dp),
                    )
                }
                ControlIcon(
                    icon = Icons.Rounded.SkipNext,
                    description = stringResource(R.string.lyrics_next),
                    tint = colors.ink,
                    size = 36.dp,
                    onClick = actions.onSkipNext,
                )
                ControlIcon(
                    icon = if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    description = stringResource(R.string.player_repeat),
                    tint = if (state.repeatMode == Player.REPEAT_MODE_OFF) colors.muted else colors.accent,
                    onClick = actions.onToggleRepeat,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xxl, vertical = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                SectionChip(stringResource(R.string.player_lyrics_title), Modifier.weight(1f)) { showLyrics = true }
                SectionChip(stringResource(R.string.queue_up_next), Modifier.weight(1f)) { showQueue = true }
            }
            Spacer(Modifier.height(Spacing.lg))
        }

        AnimatedVisibility(
            visible = showLyrics,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            PlayerLyricsScreen(
                lines = state.syncedLyrics,
                isLoading = state.isLoadingLyrics,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                isPlaying = state.isPlaying,
                isFavorite = state.isFavorite,
                currentIndex = currentIndex,
                track = state.currentTrack,
                backgroundColor = colors.page,
                onClose = { showLyrics = false },
                onMoreOptions = actions.onOpenOptions,
                onSeek = actions.onSeek,
                onTogglePlayPause = actions.onTogglePlayPause,
                onToggleFavorite = actions.onToggleFavorite,
                onSkipPrevious = actions.onSkipPrevious,
                onSkipNext = actions.onSkipNext,
                onOpenQueue = {
                    showLyrics = false
                    showQueue = true
                },
            )
        }

        if (showQueue) {
            BottomSheet(onDismiss = { showQueue = false }, sheetState = rememberModalBottomSheetState()) {
                PlayerQueueCard(
                    queue = state.queue,
                    isQueueLoading = state.isQueueLoading,
                    backgroundColor = colors.surface,
                    onTrackClick = actions.onQueueTrackClick,
                    onReorder = actions.onReorderQueue,
                    onRemove = actions.onRemoveFromQueue,
                    canReorder = state.canReorderQueue,
                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                )
            }
        }
    }
}

@Composable
private fun ControlIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 26.dp,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(imageVector = icon, contentDescription = description, tint = tint, modifier = Modifier.size(size))
    }
}

@Composable
private fun SectionChip(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = VintTheme.colors
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(ChipShape)
            .background(colors.surface)
            .border(1.dp, colors.outline, ChipShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = colors.accent,
            fontFamily = VintTheme.displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = TextSize.sm,
        )
    }
}

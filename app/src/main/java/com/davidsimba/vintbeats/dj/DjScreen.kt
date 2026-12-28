package com.davidsimba.vintbeats.dj

import com.davidsimba.vintbeats.core.ui.ProfileAvatar
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.R
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberLightPaletteColor
import com.davidsimba.vintbeats.core.designsystem.components.inputs.TextField
import com.davidsimba.vintbeats.feature.player.ui.PlaybackViewModel
import com.davidsimba.vintbeats.feature.player.ui.PlayerState
import com.davidsimba.vintbeats.feature.player.ui.components.TrackProgress

private val White: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.ink
private val Dark: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page
private val Muted: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted
private val Soft: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.soft
@Composable
fun DjScreen(
    djViewModel: DjViewModel,
    playbackViewModel: PlaybackViewModel,
    onOpenPlayer: () -> Unit = {},
) {
    val state by djViewModel.state.collectAsStateWithLifecycle()
    val userName by djViewModel.userName.collectAsStateWithLifecycle()
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val playerState by playbackViewModel.playerState.collectAsStateWithLifecycle()
    val positionMs by playbackViewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by playbackViewModel.durationMs.collectAsStateWithLifecycle()
    var showAsk by rememberSaveable { mutableStateOf(false) }
    var showBetaInfo by rememberSaveable { mutableStateOf(false) }

    val loading = state.phase == DjPhase.Loading
    val live = state.phase != DjPhase.Idle
    val startSession = { djViewModel.start(playbackViewModel) }

    // En vivo, el fondo se tiñe con el color claro de la portada actual (degradado suave hacia el fondo oscuro).
    val tint = rememberLightPaletteColor(if (live) currentTrack?.albumImageUrl else null, VintTheme.colors.accent)
    val tintAlpha by animateFloatAsState(if (live) 0.4f else 0f, tween(600), label = "dj_bg_tint")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VintTheme.colors.page)
            .background(
                Brush.verticalGradient(
                    0f to tint.copy(alpha = tintAlpha),
                    0.75f to Color.Transparent,
                )
            ),
    ) {
        if (showBetaInfo) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showBetaInfo = false },
                containerColor = VintTheme.colors.raised,
                shape = RoundedCornerShape(Radius.lg),
                title = {
                    Text(stringResource(R.string.dj_beta_title), color = VintTheme.colors.ink, fontSize = TextSize.lg, fontWeight = FontWeight.SemiBold)
                },
                text = {
                    Text(stringResource(R.string.dj_beta_message), color = VintTheme.colors.muted, fontSize = TextSize.md)
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { showBetaInfo = false }) {
                        Text(stringResource(R.string.dj_beta_ok), color = VintTheme.colors.accentLight, fontWeight = FontWeight.SemiBold)
                    }
                },
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Spacing.xl, vertical = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileAvatar()
                Spacer(Modifier.width(Spacing.md))
                Text(
                    text = stringResource(R.string.dj_title),
                    color = White,
                    fontSize = TextSize.xxxl,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.width(Spacing.md))
                BetaBadge(onClick = { showBetaInfo = true })
                Spacer(Modifier.weight(1f))
                if (live) LiveBadge()
            }
            Spacer(Modifier.height(Spacing.xl))
            DjOrb(
                live = live,
                busy = loading || state.changing,
                haloTint = tint,
                contentDescription = stringResource(
                    if (live) R.string.dj_orb_change_desc else R.string.dj_orb_start_desc
                ),
                onClick = { if (live) djViewModel.changeCourse() else startSession() },
            )
            if (live && !loading && !state.changing) {
                Text(
                    text = stringResource(R.string.dj_change_hint),
                    color = Muted,
                    fontSize = TextSize.sm,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 34.dp),
                )
            }
            Spacer(Modifier.height(if (live) Spacing.xl else 40.dp))
            when {
                loading -> Subtitle(stringResource(R.string.dj_preparing))
                state.changing -> Subtitle(stringResource(R.string.dj_changing))
                live -> key(state.caption) { Subtitle("“${state.caption}”") }
                else -> IdleText(userName = userName, error = state.error)
            }
            Spacer(Modifier.height(Spacing.xxl))
            if (!live) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.xl)
                        .padding(top = Spacing.xxxl, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(White)
                        .clickable(role = Role.Button) { startSession() },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Dark, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text = stringResource(R.string.dj_start_session),
                        color = Dark,
                        fontSize = TextSize.lg,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = 44.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { showAsk = true }
                        .padding(horizontal = Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, null, tint = Soft, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text = stringResource(R.string.dj_ask_link),
                        color = Soft,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.Bold,
                    )
                }
                }
            }
        }

        if (live) Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl)
                .padding(bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            run {
                currentTrack?.let { track ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.lg))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable(role = Role.Button, onClick = onOpenPlayer),
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = Spacing.md, top = Spacing.md, end = Spacing.md ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = track.albumImageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.sm)).background(VintTheme.colors.surface),
                        )
                        Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                            Text(
                                text = track.title,
                                color = White,
                                fontSize = TextSize.lg,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = track.artist,
                                color = Muted,
                                fontSize = TextSize.sm,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val playing = playerState is PlayerState.Playing
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(White)
                                .clickable(role = Role.Button) { playbackViewModel.togglePlayPause() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(
                                    if (playing) R.string.dj_pause else R.string.dj_play
                                ),
                                tint = Dark,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { playbackViewModel.skipToNext() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = stringResource(R.string.dj_next),
                                tint = White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    TrackProgress(
                        progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                        durationMs = durationMs,
                        onSeek = { fraction -> if (durationMs > 0) playbackViewModel.seekTo((fraction * durationMs).toLong()) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                    )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    PillButton(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.dj_ask_button), Modifier.weight(1f)) {
                        showAsk = true
                    }
                    PillButton(Icons.Rounded.Stop, stringResource(R.string.dj_stop_button), Modifier.weight(1f)) {
                        djViewModel.stop()
                    }
                }
            }
        }
    }

    if (showAsk) {
        AskSheet(
            onDismiss = { showAsk = false },
            onSend = { text ->
                showAsk = false
                djViewModel.start(playbackViewModel, text)
            },
        )
    }
}

/** Etiqueta "BETA" junto al título; al tocarla se explica por qué el servicio puede fallar. */
@Composable
private fun BetaBadge(onClick: () -> Unit) {
    Text(
        text = stringResource(R.string.dj_beta_badge),
        color = VintTheme.colors.accentLight,
        fontSize = TextSize.xs,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
        modifier = Modifier
            .clip(CircleShape)
            .border(1.dp, VintTheme.colors.accentLight.copy(alpha = 0.6f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
    )
}

@Composable
private fun LiveBadge() {
    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(VintTheme.colors.accent))
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = stringResource(R.string.dj_live_badge),
            color = White,
            fontSize = TextSize.xs,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun IdleText(userName: String, error: DjError?) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (userName.isBlank()) stringResource(R.string.dj_greeting_no_name)
            else stringResource(R.string.dj_greeting, userName),
            color = White,
            fontSize = TextSize.xxl,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(
                when (error) {
                    null -> R.string.dj_intro
                    DjError.RateLimited -> R.string.dj_error_rate_limit
                    else -> R.string.dj_error_retry
                }
            ),
            color = if (error == null) Muted else White,
            fontSize = TextSize.md,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.md),
        )
    }
}

/** Texto grande del DJ: cada vez que cambia, aparece y sube 8dp en 500ms. */
@Composable
private fun Subtitle(text: String) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val offset = with(LocalDensity.current) { 8.dp.roundToPx() }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { offset },
    ) {
        Text(
            text = text,
            color = White,
            fontSize = TextSize.xl,
            lineHeight = 25.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.xxxl),
        )
    }
}

@Composable
private fun PillButton(icon: ImageVector, text: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(Spacing.sm))
        Text(text = text, color = White, fontSize = TextSize.md, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AskSheet(onDismiss: () -> Unit, onSend: (String) -> Unit) {
    var prompt by rememberSaveable { mutableStateOf("") }
    val canSend = prompt.isNotBlank()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = VintTheme.colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.xl)
                .padding(bottom = Spacing.xl),
        ) {
            TextField(
                value = prompt,
                onValueChange = { prompt = it.take(200) },
                label = stringResource(R.string.dj_prompt_label),
                placeholder = stringResource(R.string.dj_prompt_placeholder),
                borderColor = if (canSend) White else VintTheme.colors.raised,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend(prompt) }),
            )
            Spacer(Modifier.height(Spacing.lg))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                listOf(
                    R.string.dj_suggestion_1,
                    R.string.dj_suggestion_2,
                    R.string.dj_suggestion_3,
                    R.string.dj_suggestion_4,
                ).forEach { res ->
                    val text = stringResource(res)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(Radius.xl))
                            .border(1.dp, VintTheme.colors.outline, RoundedCornerShape(Radius.xl))
                            .clickable(role = Role.Button) { prompt = text }
                            .padding(horizontal = Spacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = text, color = White, fontSize = TextSize.md, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(Spacing.xl))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(if (canSend) White else VintTheme.colors.raised)
                    .clickable(enabled = canSend, role = Role.Button) { onSend(prompt) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.dj_send),
                    color = if (canSend) Dark else VintTheme.colors.mutedDeep,
                    fontSize = TextSize.lg,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

package com.davidsimba.vintbeats.feature.player.ui

import com.davidsimba.vintbeats.core.ui.ProfileAvatar
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberLightPaletteColor
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.player.R
import com.davidsimba.vintbeats.feature.player.ui.components.TrackProgress
import kotlinx.coroutines.launch

private val ScreenColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.page
private val CardColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.surface
private val Line: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.raised
private val Secondary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted
private val Tertiary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.mutedDeep
private val Soft = Color.White.copy(alpha = 0.08f)

/** Pestaña "Juntos": sin sala, crear o entrar con un código; dentro, lo que suena y la cola compartida. */
@Composable
fun JamScreen(viewModel: PlaybackViewModel, onAddSongs: () -> Unit, onOpenPlayer: () -> Unit) {
    val jam by viewModel.jam.collectAsStateWithLifecycle()
    val room = jam
    if (room == null) JamLobby(viewModel) else JamRoom(viewModel, room, onAddSongs, onOpenPlayer)
}

@Composable
private fun JamLobby(viewModel: PlaybackViewModel) {
    val scope = rememberCoroutineScope()
    var code by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }

    fun run(action: suspend () -> Int?) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            error = action()
            busy = false
        }
    }
    val join = { if (code.isNotBlank()) run { viewModel.joinJam(code) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenColor)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            ProfileAvatar()
            Spacer(Modifier.width(Spacing.md))
            Text(
                stringResource(R.string.jam_title),
                color = Color.White,
                fontSize = TextSize.xxxl,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(48.dp))
        Box(Modifier.size(96.dp).clip(CircleShape).background(Soft), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(46.dp))
        }
        Text(
            stringResource(R.string.jam_description),
            color = Secondary,
            fontSize = TextSize.lg,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.xl, bottom = Spacing.xxxl, start = Spacing.xxl, end = Spacing.xxl),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(enabled = !busy) { run { viewModel.createJam() } },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (busy) {
                CircularProgressIndicator(color = ScreenColor, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = ScreenColor)
                Spacer(Modifier.width(Spacing.sm))
                Text(stringResource(R.string.jam_create), color = ScreenColor, fontSize = TextSize.lg, fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(modifier = Modifier.padding(vertical = Spacing.xxl), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Line))
            Text(stringResource(R.string.jam_or), color = Tertiary, fontSize = TextSize.md, modifier = Modifier.padding(horizontal = Spacing.lg))
            Box(Modifier.weight(1f).height(1.dp).background(Line))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(CardColor)
                .border(1.dp, Line, CircleShape)
                .padding(start = Spacing.xl, end = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = Tertiary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(Spacing.md))
            BasicTextField(
                value = code,
                onValueChange = { code = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = TextSize.md),
                cursorBrush = SolidColor(Color.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go, autoCorrectEnabled = false),
                keyboardActions = KeyboardActions(onGo = { join() }),
                decorationBox = { field ->
                    if (code.isEmpty()) {
                        Text(stringResource(R.string.jam_code_label), color = Tertiary, fontSize = TextSize.md, maxLines = 1)
                    }
                    field()
                },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(Spacing.sm))
            JoinPill(stringResource(R.string.jam_join), enabled = !busy && code.isNotBlank(), onClick = join)
        }
        error?.let { Text(stringResource(it), color = Color.White, fontSize = TextSize.md, modifier = Modifier.padding(top = Spacing.md)) }
    }
}

@Composable
private fun JamRoom(
    viewModel: PlaybackViewModel,
    room: JamState,
    onAddSongs: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val context = LocalContext.current
    val track by viewModel.currentTrack.collectAsStateWithLifecycle()
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val shareText = stringResource(R.string.jam_share_text, viewModel.jamLink(room.id))
    val members = room.members.coerceAtLeast(1)
    // Como en el DJ, el fondo se tiñe con el color claro de la portada.
    val tint = rememberLightPaletteColor(track?.albumImageUrl, VintTheme.colors.accent)
    val tintAlpha by animateFloatAsState(if (track != null) 0.4f else 0f, tween(600), label = "jam_bg_tint")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenColor)
            .background(Brush.verticalGradient(0f to tint.copy(alpha = tintAlpha), 0.75f to Color.Transparent)),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.lg),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar()
                    Spacer(Modifier.width(Spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.jam_title), color = Color.White, fontSize = TextSize.xxl, fontWeight = FontWeight.ExtraBold)
                        Text(
                            stringResource(R.string.jam_code, room.id.uppercase()),
                            color = Color.White,
                            fontSize = TextSize.md,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    LiveBadge(connected = room.connected)
                }
                Text(
                    text = if (room.connected) {
                        pluralStringResource(R.plurals.jam_members, members, members)
                    } else {
                        stringResource(R.string.jam_connecting)
                    },
                    color = Secondary,
                    fontSize = TextSize.md,
                    modifier = Modifier.padding(top = Spacing.lg, bottom = Spacing.md),
                )
                track?.let { PlayerCard(viewModel, it, onOpenPlayer) }
                Row(modifier = Modifier.padding(top = Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    PillButton(Icons.Rounded.Add, stringResource(R.string.jam_add), Modifier.weight(1f), onAddSongs)
                    PillButton(Icons.Rounded.Share, stringResource(R.string.jam_share), Modifier.weight(1f)) {
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
                        context.startActivity(Intent.createChooser(send, null))
                    }
                    PillButton(Icons.AutoMirrored.Rounded.Logout, stringResource(R.string.jam_exit), Modifier.weight(1f), viewModel::leaveJam)
                }
                Text(
                    stringResource(R.string.jam_queue, queue.size),
                    color = Color.White,
                    fontSize = TextSize.lg,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = Spacing.xxl, bottom = Spacing.sm),
                )
                if (queue.isEmpty()) {
                    Text(
                        stringResource(R.string.queue_empty),
                        color = Tertiary,
                        fontSize = TextSize.md,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xxl),
                    )
                }
            }
            itemsIndexed(queue) { _, next -> QueueRow(next) { viewModel.skipToQueueTrack(next) } }
        }
    }
}

@Composable
private fun LiveBadge(connected: Boolean) {
    Row(
        modifier = Modifier.height(28.dp).clip(CircleShape).background(Soft).padding(horizontal = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(if (connected) VintTheme.colors.accent else Tertiary))
        Spacer(Modifier.width(Spacing.sm))
        Text(stringResource(R.string.jam_live), color = Color.White, fontSize = TextSize.xs, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
    }
}

/** La misma tarjeta de reproductor que el DJ al aire. */
@Composable
private fun PlayerCard(viewModel: PlaybackViewModel, track: Track, onOpenPlayer: () -> Unit) {
    val state by viewModel.playerState.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
    val playing = state is PlayerState.Playing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(role = Role.Button, onClick = onOpenPlayer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = Spacing.md, top = Spacing.md, end = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Cover(track.albumImageUrl, 48.dp, 8.dp)
            Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                Text(track.title, color = Color.White, fontSize = TextSize.lg, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Secondary, fontSize = TextSize.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White).clickable(role = Role.Button) { viewModel.togglePlayPause() },
                contentAlignment = Alignment.Center,
            ) {
                if (state is PlayerState.Loading) {
                    CircularProgressIndicator(color = ScreenColor, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        stringResource(if (playing) R.string.jam_pause else R.string.jam_play),
                        tint = ScreenColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            IconButton(onClick = viewModel::skipToNext) {
                Icon(Icons.Rounded.SkipNext, stringResource(R.string.jam_next), tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
        TrackProgress(
            progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
            durationMs = durationMs,
            onSeek = { fraction -> if (durationMs > 0) viewModel.seekTo((fraction * durationMs).toLong()) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
        )
    }
}

@Composable
private fun QueueRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(track.albumImageUrl, 48.dp, 8.dp)
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontSize = TextSize.md, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Secondary, fontSize = TextSize.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (track.durationText.isNotBlank()) {
            Spacer(Modifier.width(Spacing.md))
            Text(
                track.durationText,
                color = Secondary,
                fontSize = TextSize.xs,
                modifier = Modifier.clip(CircleShape).background(CardColor).padding(horizontal = Spacing.md, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun Cover(url: String?, size: Dp, corner: Dp) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(size).clip(RoundedCornerShape(corner)).background(Line),
    )
}

@Composable
private fun PillButton(icon: ImageVector, text: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.height(44.dp).clip(CircleShape).background(Soft).clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(Spacing.sm))
        Text(text, color = Color.White, fontSize = TextSize.md, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun JoinPill(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(if (enabled) Color.White else Line)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (enabled) ScreenColor else Tertiary, fontSize = TextSize.md, fontWeight = FontWeight.ExtraBold)
    }
}

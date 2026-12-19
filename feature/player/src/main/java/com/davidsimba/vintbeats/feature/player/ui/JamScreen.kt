package com.davidsimba.vintbeats.feature.player.ui

import android.content.Intent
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
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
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
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberPaletteColor
import com.davidsimba.vintbeats.core.designsystem.theme.VintRed
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.player.R
import kotlinx.coroutines.launch

private val ScreenColor = Color(0xFF0E0E10)
private val CardColor = Color(0xFF1C1C1F)
private val Line = Color(0xFF27272A)
private val Secondary = Color(0xFFA1A1AA)
private val Tertiary = Color(0xFF71717A)
private val RedTint = VintRed.copy(alpha = 0.16f)

/** Pestaña "Juntos": sin sala, crear o entrar con un código; dentro, lo que suena y la cola compartida. */
@Composable
fun JamScreen(viewModel: PlaybackViewModel, onAddSongs: () -> Unit) {
    val jam by viewModel.jam.collectAsStateWithLifecycle()
    val room = jam
    if (room == null) JamLobby(viewModel) else JamRoom(viewModel, room, onAddSongs)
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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.jam_title),
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(48.dp))
        Box(Modifier.size(96.dp).clip(CircleShape).background(RedTint), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Group, contentDescription = null, tint = VintRed, modifier = Modifier.size(46.dp))
        }
        Text(
            stringResource(R.string.jam_description),
            color = Secondary,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(VintRed)
                .clickable(enabled = !busy) { run { viewModel.createJam() } },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (busy) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.jam_create), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(modifier = Modifier.padding(vertical = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Line))
            Text(stringResource(R.string.jam_or), color = Tertiary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 14.dp))
            Box(Modifier.weight(1f).height(1.dp).background(Line))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(CircleShape)
                .background(CardColor)
                .border(1.dp, Line, CircleShape)
                .padding(start = 18.dp, end = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = Tertiary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = code,
                onValueChange = { code = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(VintRed),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go, autoCorrectEnabled = false),
                keyboardActions = KeyboardActions(onGo = { join() }),
                decorationBox = { field ->
                    if (code.isEmpty()) {
                        Text(stringResource(R.string.jam_code_label), color = Tertiary, fontSize = 14.sp, maxLines = 1)
                    }
                    field()
                },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            RedPill(stringResource(R.string.jam_join), enabled = !busy && code.isNotBlank(), onClick = join)
        }
        error?.let { Text(stringResource(it), color = VintRed, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp)) }
    }
}

@Composable
private fun JamRoom(viewModel: PlaybackViewModel, room: JamState, onAddSongs: () -> Unit) {
    val context = LocalContext.current
    val track by viewModel.currentTrack.collectAsStateWithLifecycle()
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val shareText = stringResource(R.string.jam_share_text, viewModel.jamLink(room.id))

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ScreenColor).statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.jam_room_title), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        stringResource(R.string.jam_code, room.id.uppercase()),
                        color = VintRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                CircleButton(Icons.Rounded.Share, stringResource(R.string.jam_share), Color.White, CardColor) {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
                    context.startActivity(Intent.createChooser(send, null))
                }
                Spacer(Modifier.width(10.dp))
                CircleButton(Icons.AutoMirrored.Rounded.Logout, stringResource(R.string.jam_leave), VintRed, RedTint, viewModel::leaveJam)
            }
            Members(room)
            track?.let { NowPlayingCard(viewModel, it) }
            Row(modifier = Modifier.padding(top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.jam_queue, queue.size),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                RedPill(stringResource(R.string.jam_add), icon = Icons.Rounded.Add, soft = true, onClick = onAddSongs)
            }
            if (queue.isEmpty()) {
                Text(
                    stringResource(R.string.queue_empty),
                    color = Tertiary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                )
            }
        }
        itemsIndexed(queue) { _, next -> QueueRow(next) { viewModel.skipToQueueTrack(next) } }
    }
}

/** El servidor solo dice cuántos hay: un avatar por oyente, hasta tres. */
@Composable
private fun Members(room: JamState) {
    val members = room.members.coerceAtLeast(1)
    Row(modifier = Modifier.padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
            repeat(members.coerceAtMost(3)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RedTint.compositeOver(CardColor))
                        .border(2.dp, ScreenColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = VintRed, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (room.connected) {
                pluralStringResource(R.plurals.jam_members, members, members)
            } else {
                stringResource(R.string.jam_connecting)
            },
            color = Secondary,
            fontSize = 14.sp,
        )
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(8.dp).clip(CircleShape).background(if (room.connected) Color(0xFF22C55E) else Tertiary))
    }
}

@Composable
private fun NowPlayingCard(viewModel: PlaybackViewModel, track: Track) {
    val state by viewModel.playerState.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
    val playing = state is PlayerState.Playing
    val color = rememberPaletteColor(track.albumImageUrl)

    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(color).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Cover(track.albumImageUrl, 84.dp, 12.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(if (playing) R.string.jam_now_playing else R.string.jam_paused),
                    color = VintRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Text(track.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Secondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
        Box(Modifier.fillMaxWidth().padding(top = 16.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))) {
            Box(Modifier.fillMaxWidth(progress).height(4.dp).background(VintRed))
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(time(positionMs), color = Secondary, fontSize = 11.sp)
            Text(if (durationMs > 0) time(durationMs) else track.durationText, color = Secondary, fontSize = 11.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { viewModel.skipToPrevious() }) {
                Icon(Icons.Rounded.SkipPrevious, stringResource(R.string.jam_previous), tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Box(
                modifier = Modifier.size(60.dp).clip(CircleShape).background(VintRed).clickable(onClick = viewModel::togglePlayPause),
                contentAlignment = Alignment.Center,
            ) {
                if (state is PlayerState.Loading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                } else {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        stringResource(if (playing) R.string.jam_pause else R.string.jam_play),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            IconButton(onClick = viewModel::skipToNext) {
                Icon(Icons.Rounded.SkipNext, stringResource(R.string.jam_next), tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun QueueRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(track.albumImageUrl, 48.dp, 8.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Secondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (track.durationText.isNotBlank()) {
            Spacer(Modifier.width(10.dp))
            Text(
                track.durationText,
                color = Secondary,
                fontSize = 11.sp,
                modifier = Modifier.clip(CircleShape).background(CardColor).padding(horizontal = 10.dp, vertical = 4.dp),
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
private fun CircleButton(icon: ImageVector, label: String, tint: Color, background: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(44.dp).clip(CircleShape).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/** Pastilla roja; [soft] la pinta en rojo tenue. */
@Composable
private fun RedPill(text: String, onClick: () -> Unit, enabled: Boolean = true, soft: Boolean = false, icon: ImageVector? = null) {
    val content = if (soft) VintRed else Color.White
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(if (soft || !enabled) RedTint else VintRed)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = if (enabled) content else Tertiary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

private fun time(ms: Long): String {
    val seconds = ms / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

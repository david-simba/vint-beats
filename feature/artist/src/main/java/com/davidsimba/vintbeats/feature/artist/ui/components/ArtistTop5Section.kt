package com.davidsimba.vintbeats.feature.artist.ui.components

import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import com.davidsimba.vintbeats.core.designsystem.components.layout.NowPlayingBars
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.artist.R

private val RowMinHeight = 72.dp
private val NumberWidth = 44.dp
private val CoverSize = 56.dp

/** Otros artistas de la canción (sin el artista de la página); vacío si es solo de él. */
internal fun otherArtists(track: Track, pageArtist: String): String =
    track.artist.split(",", "&", " x ", " feat. ")
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.equals(pageArtist.trim(), ignoreCase = true) }
        .joinToString(", ")

/** "Top 5 de <artista>": lista vertical con las 5 canciones más populares. Se oculta si no hay canciones. */
@Composable
fun ArtistTop5Section(
    artistName: String,
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    onTrackMenuClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
) {
    val top = tracks.take(5)
    if (top.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.artist_top5_title, artistName),
            color = Color.White,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.sm),
        )
        top.forEachIndexed { index, track ->
            Top5Row(
                number = index + 1,
                track = track,
                onClick = { onTrackClick(track) },
                onMenuClick = { onTrackMenuClick(track) },
                isActive = playbackState.isActive(track.id),
                isPlaying = playbackState.isPlaying(track.id),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Top5Row(
    number: Int,
    track: Track,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    isActive: Boolean,
    isPlaying: Boolean,
) {
    val density = LocalDensity.current
    val strokePx = with(density) { 1.5.dp.toPx() }
    // El número es decorativo: su tamaño no sigue la fuente del sistema para que quepa siempre en 44dp.
    val numberSize = (58f / density.fontScale).sp
    val description = stringResource(R.string.artist_top5_item, number, track.title, track.artist)
    val longClickLabel = stringResource(R.string.artist_track_options, track.title)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = RowMinHeight)
                .semantics(mergeDescendants = true) { contentDescription = description }
                .combinedClickable(
                    role = Role.Button,
                    onClickLabel = null,
                    onLongClickLabel = longClickLabel,
                    onClick = onClick,
                    onLongClick = onMenuClick,
                )
                .padding(start = Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(NumberWidth), contentAlignment = Alignment.Center) {
                Text(
                    text = number.toString(),
                    style = TextStyle(
                        fontSize = numberSize,
                        fontWeight = FontWeight.ExtraBold,
                        color = VintTheme.colors.muted.copy(alpha = 0.6f),
                        drawStyle = Stroke(width = strokePx),
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both,
                        ),
                    ),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.wrapContentSize(unbounded = true).clearAndSetSemantics { },
                )
            }
            Spacer(Modifier.width(Spacing.md))
            AsyncImage(
                model = track.albumImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(CoverSize)
                    .clip(RoundedCornerShape(Radius.sm))
                    .background(VintTheme.colors.surface),
            )
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isActive) {
                        NowPlayingBars(isPlaying = isPlaying)
                        Spacer(Modifier.width(Spacing.sm))
                    }
                    Text(
                        text = track.title,
                        color = if (isActive) VintTheme.colors.accentLight else VintTheme.colors.ink,
                        fontSize = TextSize.lg,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Text(
                    text = track.artist,
                    color = VintTheme.colors.muted,
                    fontSize = TextSize.md,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onMenuClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = longClickLabel,
                tint = VintTheme.colors.muted,
            )
        }
        Spacer(Modifier.width(Spacing.sm))
    }
}

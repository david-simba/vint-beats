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

private val RowMinHeight = 64.dp
private val RankWidth = 28.dp
private val CoverSize = 48.dp

/** Otros artistas de la canción (sin el artista de la página); vacío si es solo de él. */
internal fun otherArtists(track: Track, pageArtist: String): String =
    track.artist.split(",", "&", " x ", " feat. ")
        .map { it.trim() }
        .filter { it.isNotBlank() && !it.equals(pageArtist.trim(), ignoreCase = true) }
        .joinToString(", ")

/**
 * "Top 5 de <artista>": las 5 canciones más populares en una sola tarjeta, con el puesto, la portada,
 * el título y el artista. La que suena resalta su puesto con las barras y el título en acento.
 * Se oculta si no hay canciones.
 */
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
            color = VintTheme.colors.ink,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.md),
        )
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.lg)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.xl))
                .background(VintTheme.colors.surface)
                .padding(vertical = Spacing.xs),
        ) {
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
                .padding(start = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(RankWidth).clearAndSetSemantics { },
                contentAlignment = Alignment.Center,
            ) {
                if (isActive) {
                    NowPlayingBars(isPlaying = isPlaying)
                } else {
                    Text(
                        text = number.toString(),
                        color = VintTheme.colors.muted,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(Spacing.sm))
            AsyncImage(
                model = track.albumImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(CoverSize)
                    .clip(RoundedCornerShape(Radius.sm))
                    .background(VintTheme.colors.raised),
            )
            Spacer(Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isActive) VintTheme.colors.accentLight else VintTheme.colors.ink,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    color = VintTheme.colors.muted,
                    fontSize = TextSize.sm,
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
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

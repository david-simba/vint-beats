package com.davidsimba.vintbeats.feature.home.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.rounded.AutoAwesome
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.foundation.shape.CircleShape
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.home.R

private const val COLLAPSED_COUNT = 4

@Composable
fun QuickMixSection(
    tracks: List<Track>,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onMenuClick: (Track) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = tracks.take(COLLAPSED_COUNT)

    Column(modifier = modifier.padding(bottom = Spacing.xxxl)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.home_seleccion_rapida),
                color = VintTheme.colors.ink,
                fontSize = TextSize.xl,
                fontWeight = FontWeight.ExtraBold,
            )
            if (tracks.size > COLLAPSED_COUNT) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(onClick = onSeeAllClick)
                        .padding(start = Spacing.md),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = stringResource(R.string.home_ver_todo),
                        color = VintTheme.colors.muted,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        // Una sola tarjeta: cabecera con el mosaico y "Reproducir", y debajo las canciones.
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.xl, vertical = Spacing.md)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(VintTheme.colors.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(Radius.md))
                        .background(Brush.linearGradient(listOf(VintTheme.colors.accent, VintTheme.colors.accentDeep))),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VintTheme.colors.onAccent,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Text(
                    text = stringResource(DsR.string.playlist_count, tracks.size),
                    color = VintTheme.colors.muted,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(VintTheme.colors.ink)
                        .clickable { tracks.firstOrNull()?.let { onTrackSelected(it, tracks.drop(1)) } }
                        .padding(start = Spacing.md, end = Spacing.lg),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = VintTheme.colors.page, modifier = Modifier.size(22.dp))
                    Text(
                        text = stringResource(DsR.string.action_play),
                        color = VintTheme.colors.page,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            visible.forEachIndexed { index, track ->
                ParaTiCardRow(
                    track = track,
                    onClick = { onTrackSelected(track, tracks.drop(index + 1)) },
                    onMenuClick = { onMenuClick(track) },
                )
            }
            Spacer(Modifier.height(Spacing.xs))
        }
    }
}

/** Fila compacta para dentro de la tarjeta de "Para ti". */
@Composable
private fun ParaTiCardRow(track: Track, onClick: () -> Unit, onMenuClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(start = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        AsyncImage(
            model = track.albumImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(Radius.xs))
                .background(VintTheme.colors.raised),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = VintTheme.colors.ink,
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
        IconButton(onClick = onMenuClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = stringResource(R.string.home_mas_opciones),
                tint = VintTheme.colors.muted,
            )
        }
    }
}

@Composable
internal fun ParaTiRow(
    track: Track,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(start = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        AsyncImage(
            model = track.albumImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(VintTheme.colors.surface),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = VintTheme.colors.ink,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                color = VintTheme.colors.muted,
                fontSize = TextSize.md,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onMenuClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = stringResource(R.string.home_mas_opciones),
                tint = VintTheme.colors.muted,
            )
        }
    }
}

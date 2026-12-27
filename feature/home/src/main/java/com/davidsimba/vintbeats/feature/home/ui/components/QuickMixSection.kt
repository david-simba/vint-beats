package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.components.background.rememberPaletteColor
import androidx.compose.ui.graphics.Brush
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
        // La primera canción va destacada; el resto, en filas.
        visible.firstOrNull()?.let { featured ->
            ParaTiFeatured(
                track = featured,
                onClick = { onTrackSelected(featured, tracks.drop(1)) },
                modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.md),
            )
        }
        visible.drop(1).forEachIndexed { i, track ->
            ParaTiRow(
                track = track,
                onClick = { onTrackSelected(track, tracks.drop(i + 2)) },
                onMenuClick = { onMenuClick(track) },
            )
        }
    }
}

/** Tarjeta grande de la primera canción: portada, título, artista y un botón de play, teñida con el color de la portada. */
@Composable
private fun ParaTiFeatured(track: Track, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tint = rememberPaletteColor(track.albumImageUrl)
    val shape = RoundedCornerShape(Radius.lg)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(tint, VintTheme.colors.surface)))
            .clickable(onClick = onClick)
            .padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        AsyncImage(
            model = track.albumImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(VintTheme.colors.surface),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = VintTheme.colors.ink,
                fontSize = TextSize.xl,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                color = VintTheme.colors.ink.copy(alpha = 0.7f),
                fontSize = TextSize.md,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(end = Spacing.sm)
                .size(44.dp)
                .clip(CircleShape)
                .background(VintTheme.colors.ink),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = VintTheme.colors.page,
                modifier = Modifier.size(26.dp),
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

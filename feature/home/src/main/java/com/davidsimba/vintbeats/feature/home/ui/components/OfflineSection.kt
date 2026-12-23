package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.core.model.Track

private val CardColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.surface
private val DividerColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.raised
private val Muted: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted

/** "Disponible sin conexión": una tarjeta con dos filas, las descargas y las escuchadas hace poco. */
@Composable
fun OfflineSection(
    downloaded: List<Track>,
    cached: List<Track>,
    onDownloadsClick: () -> Unit,
    onRecentlyListenedClick: () -> Unit,
    onPlay: (List<Track>) -> Unit,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
) {
    // Sin descargas ni escuchadas no hay nada que ofrecer: la sección no aparece.
    if (downloaded.isEmpty() && cached.isEmpty()) return
    Column(modifier = modifier.padding(top = Spacing.lg, bottom = Spacing.xxxl)) {
        Text(
            text = stringResource(DsR.string.offline_section_title),
            color = VintTheme.colors.ink,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = Spacing.xl),
        )
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.md)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(CardColor)
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        ) {
            AnimatedVisibility(visible = !isOnline) { OfflineBadge() }
            if (downloaded.isNotEmpty()) {
                OfflineRow(
                    title = stringResource(DsR.string.downloads_title),
                    subtitle = pluralStringResource(DsR.plurals.offline_downloads_count, downloaded.size, downloaded.size),
                    tracks = downloaded,
                    playDescription = stringResource(DsR.string.offline_play_downloads),
                    onClick = onDownloadsClick,
                    onPlay = { onPlay(downloaded) },
                )
            }
            if (downloaded.isNotEmpty() && cached.isNotEmpty()) {
                HorizontalDivider(thickness = 1.dp, color = DividerColor)
            }
            if (cached.isNotEmpty()) {
                OfflineRow(
                    title = stringResource(DsR.string.offline_recent_title),
                    subtitle = pluralStringResource(DsR.plurals.offline_recent_count, cached.size, cached.size),
                    tracks = cached,
                    playDescription = stringResource(DsR.string.offline_play_recent),
                    onClick = onRecentlyListenedClick,
                    onPlay = { onPlay(cached) },
                )
            }
        }
    }
}

/** Etiqueta "SIN CONEXIÓN" que aparece arriba de las filas mientras el teléfono no tiene internet. */
@Composable
private fun OfflineBadge() {
    Box(modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.xs)) {
        Row(
            modifier = Modifier
                .height(24.dp)
                .clip(CircleShape)
                .background(VintTheme.colors.raised)
                .padding(horizontal = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).background(Muted, CircleShape))
            Text(
                text = stringResource(DsR.string.offline_badge),
                color = VintTheme.colors.soft,
                fontSize = TextSize.xs,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
                modifier = Modifier.padding(start = Spacing.sm),
            )
        }
    }
}

@Composable
private fun OfflineRow(
    title: String,
    subtitle: String,
    tracks: List<Track>,
    playDescription: String,
    onClick: () -> Unit,
    onPlay: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlappedCovers(tracks)
        Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.lg)) {
            Text(
                text = title,
                color = VintTheme.colors.ink,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = subtitle, color = Muted, fontSize = TextSize.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // Área táctil de 44dp alrededor del círculo visible de 40dp.
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(enabled = tracks.isNotEmpty(), role = Role.Button, onClick = onPlay)
                .semantics { contentDescription = playDescription },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(VintTheme.colors.ink, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = VintTheme.colors.page, modifier = Modifier.size(24.dp))
            }
        }
    }
}

/** Portadas de las 2 primeras canciones: la primera delante (42dp) y la segunda detrás (40dp), corrida 20dp. Sin segunda canción, detrás va un recuadro gris. */
@Composable
private fun OverlappedCovers(tracks: List<Track>) {
    Box(modifier = Modifier.width(62.dp).height(42.dp)) {
        Cover(tracks.getOrNull(1), size = 40, modifier = Modifier.align(Alignment.CenterStart))
        Cover(tracks.getOrNull(0), size = 42, modifier = Modifier.align(Alignment.CenterStart).offset(x = 20.dp))
    }
}

@Composable
private fun Cover(track: Track?, size: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Radius.sm)
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(shape)
            .background(DividerColor)
            .border(2.dp, CardColor, shape),
    ) {
        if (track != null) {
            AsyncImage(
                model = track.albumImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

package com.davidsimba.vintbeats.feature.profile.ui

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.data.stats.ArtistStat
import com.davidsimba.vintbeats.core.data.stats.TrackStat
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.PageBg
import com.davidsimba.vintbeats.feature.profile.ui.components.PageCard
import com.davidsimba.vintbeats.feature.profile.ui.components.PageDim
import com.davidsimba.vintbeats.feature.profile.ui.components.PageLine
import com.davidsimba.vintbeats.feature.profile.ui.components.PageMuted
import com.davidsimba.vintbeats.feature.profile.ui.components.PageText
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePage

@Composable
fun StatsScreen(onBack: () -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val totals by viewModel.totals.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }

    ProfilePage(title = stringResource(R.string.stats_title), onBack = onBack) {
        val current = totals
        if (current == null) return@ProfilePage
        if (current.isEmpty) {
            Text(
                text = stringResource(R.string.stats_empty),
                color = PageMuted,
                fontSize = TextSize.lg,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 80.dp, start = Spacing.md, end = Spacing.md),
            )
            return@ProfilePage
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SummaryCard(current.plays.toString(), stringResource(R.string.stats_plays), Modifier.weight(1f))
            SummaryCard(formatListened(current.listenedMs), stringResource(R.string.stats_time), Modifier.weight(1f))
            SummaryCard(current.artists.toString(), stringResource(R.string.stats_artists), Modifier.weight(1f))
        }

        if (artists.isNotEmpty()) {
            SectionTitle(stringResource(R.string.stats_top_artists))
            val most = artists.first().plays.coerceAtLeast(1)
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.xl)).background(PageCard).padding(vertical = Spacing.sm),
            ) {
                artists.forEachIndexed { index, artist -> ArtistRow(index + 1, artist, most) }
            }
        }

        if (tracks.isNotEmpty()) {
            SectionTitle(stringResource(R.string.stats_top_tracks))
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.xl)).background(PageCard).padding(vertical = Spacing.sm),
            ) {
                tracks.forEachIndexed { index, track -> TrackRow(index + 1, track) }
            }
        }

        Text(
            text = stringResource(R.string.stats_clear),
            color = VintTheme.colors.accent,
            fontSize = TextSize.md,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xxxl)
                .clip(RoundedCornerShape(Radius.md))
                .clickable(role = Role.Button) { confirmClear = true }
                .padding(vertical = Spacing.md),
        )
        Text(
            text = stringResource(R.string.stats_local_note),
            color = PageDim,
            fontSize = TextSize.sm,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.stats_clear_title)) },
            text = { Text(stringResource(R.string.stats_clear_body)) },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; viewModel.clear() }) {
                    Text(stringResource(R.string.stats_clear_confirm), color = VintTheme.colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.stats_clear_cancel)) }
            },
        )
    }
}

@Composable
private fun SummaryCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(Radius.xl)).background(PageCard).padding(vertical = Spacing.lg, horizontal = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = PageText, fontSize = TextSize.xxl, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(label, color = PageMuted, fontSize = TextSize.sm, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = PageText,
        fontSize = TextSize.xl,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(top = Spacing.xxxl, bottom = Spacing.md),
    )
}

@Composable
private fun ArtistRow(rank: Int, artist: ArtistStat, most: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Rank(rank)
        Cover(artist.thumbnailUrl, artist.name, CircleShape)
        Column(modifier = Modifier.weight(1f).padding(start = Spacing.md)) {
            Text(artist.name, color = PageText, fontSize = TextSize.lg, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(
                modifier = Modifier.padding(top = Spacing.sm).fillMaxWidth().height(4.dp).clip(CircleShape).background(PageLine),
            ) {
                Box(
                    modifier = Modifier.fillMaxHeight().fillMaxWidth(artist.plays.toFloat() / most).clip(CircleShape).background(PageText),
                )
            }
        }
        Text(
            text = pluralStringResource(R.plurals.stats_plays_count, artist.plays, artist.plays),
            color = PageMuted,
            fontSize = TextSize.md,
            modifier = Modifier.padding(start = Spacing.md),
        )
    }
}

@Composable
private fun TrackRow(rank: Int, track: TrackStat) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Rank(rank)
        Cover(track.thumbnailUrl, track.title, RoundedCornerShape(Radius.sm))
        Column(modifier = Modifier.weight(1f).padding(start = Spacing.md)) {
            Text(track.title, color = PageText, fontSize = TextSize.lg, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = PageMuted, fontSize = TextSize.md, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = pluralStringResource(R.plurals.stats_plays_count, track.plays, track.plays),
            color = PageMuted,
            fontSize = TextSize.md,
            modifier = Modifier.padding(start = Spacing.md),
        )
    }
}

@Composable
private fun Rank(rank: Int) {
    Text(
        text = rank.toString(),
        color = if (rank == 1) PageText else PageDim,
        fontSize = TextSize.md,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(26.dp),
    )
}

@Composable
private fun Cover(url: String?, description: String, shape: androidx.compose.ui.graphics.Shape) {
    AsyncImage(
        model = url,
        contentDescription = description,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(44.dp).clip(shape).background(PageLine),
    )
}

/** "3 h 20 min" o "45 min"; con menos de un minuto, "<1 min". */
private fun formatListened(ms: Long): String {
    val minutes = ms / 60_000
    return when {
        minutes < 1 -> "<1 min"
        minutes < 60 -> "$minutes min"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }
}

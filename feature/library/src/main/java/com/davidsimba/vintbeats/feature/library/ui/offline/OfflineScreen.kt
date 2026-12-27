package com.davidsimba.vintbeats.feature.library.ui.offline

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionAppBar
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionHeader
import com.davidsimba.vintbeats.core.designsystem.components.collection.rememberScrollAppBarAlpha
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackCard
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState

/** "Escuchadas hace poco": canciones que ya escuchaste completas y quedaron guardadas solas; suenan sin internet. */
@Composable
fun OfflineScreen(
    onBack: () -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: OfflineViewModel = hiltViewModel(),
) {
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val appBarAlpha = rememberScrollAppBarAlpha(lazyListState)
    val title = stringResource(DsR.string.offline_recent_title)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient),
        ) {
            item {
                CollectionHeader(
                    title = title,
                    subtitle = if (tracks.isEmpty()) {
                        stringResource(DsR.string.offline_recent_empty_short)
                    } else {
                        pluralStringResource(DsR.plurals.offline_recent_count, tracks.size, tracks.size)
                    },
                    imageUrl = null,
                    placeholderIcon = Icons.Rounded.CloudOff,
                    isPlaying = playbackState.isPlayingFrom(tracks.map { it.id }),
                    onPlayAll = if (tracks.isNotEmpty()) ({ onPlayAll(tracks) }) else null,
                    onShuffle = if (tracks.isNotEmpty()) ({ onPlayAll(tracks.shuffled()) }) else null,
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg)),
                ) {
                    if (tracks.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp, horizontal = Spacing.xxxl),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(DsR.string.offline_recent_empty),
                                color = VintTheme.colors.muted,
                                fontSize = TextSize.md,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        Spacer(Modifier.height(Spacing.sm))
                        tracks.forEach { track ->
                            TrackCard(
                                title = track.title,
                                artist = track.artist,
                                thumbnailUrl = track.albumImageUrl,
                                isActive = playbackState.isActive(track.id),
                                isPlaying = playbackState.isPlaying(track.id),
                                onClick = { onTrackClick(track, tracks) },
                            )
                        }
                    }
                    Spacer(Modifier.height(100.dp))
                }
            }
        }

        CollectionAppBar(
            title = title,
            alpha = appBarAlpha,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart).zIndex(1f),
        )
    }
}

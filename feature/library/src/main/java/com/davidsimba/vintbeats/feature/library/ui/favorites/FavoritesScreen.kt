package com.davidsimba.vintbeats.feature.library.ui.favorites

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.model.SavedTrack
import com.davidsimba.vintbeats.core.model.subtitle
import com.davidsimba.vintbeats.core.model.toTrack
import com.davidsimba.vintbeats.core.ui.AddToPlaylistController
import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import com.davidsimba.vintbeats.core.common.QueueController
import com.davidsimba.vintbeats.core.ui.TrackActionsViewModel
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionAppBar
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionHeader
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackOptionsBottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackCard
import com.davidsimba.vintbeats.core.designsystem.components.collection.rememberScrollAppBarAlpha
import com.davidsimba.vintbeats.feature.library.R
import com.davidsimba.vintbeats.core.designsystem.R as DsR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onTrackClick: (Int, List<SavedTrack>) -> Unit,
    onPlayAll: (List<SavedTrack>) -> Unit = {},
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: FavoritesViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val appBarAlpha = rememberScrollAppBarAlpha(lazyListState)

    var selectedTrack by remember { mutableStateOf<SavedTrack?>(null) }

    val subtitle = if (favorites.isEmpty()) stringResource(R.string.favorites_empty_short)
                   else stringResource(R.string.favorites_count, favorites.size)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient)
        ) {
            item {
                CollectionHeader(
                    title = stringResource(DsR.string.favorites_title),
                    subtitle = subtitle,
                    imageUrl = null,
                    placeholderIcon = Icons.Rounded.Favorite,
                    iconTint = VintTheme.colors.accentLight,
                    isPlaying = playbackState.isPlayingFrom(favorites.map { it.trackId }),
                    onPlayAll = if (favorites.isNotEmpty()) {
                        { onPlayAll(favorites) }
                    } else null,
                    onShuffle = if (favorites.isNotEmpty()) {
                        { onPlayAll(favorites.shuffled()) }
                    } else null,
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                ) {
                    if (favorites.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.favorites_empty),
                                color = VintTheme.colors.muted,
                                fontSize = TextSize.md
                            )
                        }
                    } else {
                        Spacer(Modifier.height(Spacing.sm))
                        favorites.forEach { track ->
                            TrackCard(
                                title = track.trackTitle,
                                artist = track.subtitle(),
                                thumbnailUrl = track.trackThumbnailUrl,
                                isActive = playbackState.isActive(track.trackId),
                                isPlaying = playbackState.isPlaying(track.trackId),
                                onClick = { onTrackClick(track.id, favorites) },
                                trailingContent = {
                                    IconButton(
                                        onClick = { selectedTrack = track },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = null,
                                            tint = VintTheme.colors.muted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(100.dp))
                }
            }
        }

        CollectionAppBar(
            title = stringResource(DsR.string.favorites_title),
            alpha = appBarAlpha,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart).zIndex(1f)
        )
    }

    selectedTrack?.let { savedTrack ->
        val track = savedTrack.toTrack()
        TrackOptionsBottomSheet(
            isFavorite = true,
            isDownloaded = !savedTrack.audioFilePath.isNullOrEmpty() ||
                savedTrack.trackId in downloadedTrackIds,
            isDownloading = downloadingTrackIds.contains(savedTrack.trackId),
            isCurrentlyPlaying = playbackState.isActive(savedTrack.trackId),
            onDownload = {
                trackActionsViewModel.downloadTrack(track)
                selectedTrack = null
            },
            onToggleFavorite = {
                trackActionsViewModel.toggleFavorite(track)
                selectedTrack = null
            },
            onAddToPlaylist = {
                AddToPlaylistController.pendingTrack = track
                selectedTrack = null
                onNavigateToAddToPlaylist()
            },
            onAddToQueue = {
                QueueController.addToQueue(track)
                selectedTrack = null
            },
            onDismiss = { selectedTrack = null }
        )
    }
}

package com.davidsimba.vintbeats.feature.playlist

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.designsystem.components.collection.FloatingCircleButton
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import com.davidsimba.vintbeats.core.ui.downloadAllState
import com.davidsimba.vintbeats.core.designsystem.components.feedback.LocalIsOnline
import com.davidsimba.vintbeats.core.designsystem.components.feedback.NoConnectionState
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.material.icons.rounded.LibraryMusic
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
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.ui.AddToPlaylistController
import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import com.davidsimba.vintbeats.core.common.QueueController
import com.davidsimba.vintbeats.core.ui.TrackActionsViewModel
import com.davidsimba.vintbeats.core.designsystem.components.collection.FloatingBackButton
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionHeader
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackOptionsBottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackCard
import com.davidsimba.vintbeats.core.designsystem.R as DsR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    onBack: () -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: PlaylistViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteTrackIds by trackActionsViewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()
    val queuedTrackIds by trackActionsViewModel.queuedTrackIds.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()

    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    val isOnline = LocalIsOnline.current
    LaunchedEffect(isOnline) {
        if (isOnline && uiState is PlaylistUiState.Error) viewModel.load()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is PlaylistUiState.Loading -> {
                PlaylistSkeleton()
            }

            is PlaylistUiState.Error -> {
                if (!isOnline) {
                    NoConnectionState(onRetry = viewModel::load)
                } else {
                    Text(
                        text = state.message,
                        color = VintTheme.colors.muted,
                        fontSize = TextSize.md,
                        modifier = Modifier.align(Alignment.Center).padding(Spacing.xxl)
                    )
                }
            }

            is PlaylistUiState.Success -> {
                val detail = state.detail
                val subtitle = stringResource(DsR.string.playlist_count, detail.tracks.size)

                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient)
                ) {
                    item {
                        CollectionHeader(
                            title = detail.title,
                            subtitle = subtitle,
                            imageUrl = detail.thumbnailUrl,
                            placeholderIcon = Icons.Rounded.LibraryMusic,
                            isPlaying = playbackState.isPlayingFrom(detail.tracks.map { it.id }),
                            onPlayAll = if (detail.tracks.isNotEmpty()) {
                                {
                                    playbackState.notifyPlaying(detail.title)
                                    onPlayAll(detail.tracks)
                                }
                            } else null,
                            onShuffle = if (detail.tracks.isNotEmpty()) {
                                {
                                    playbackState.notifyPlaying(detail.title)
                                    onPlayAll(detail.tracks.shuffled())
                                }
                            } else null,
                            onDownloadAll = if (detail.tracks.isNotEmpty()) {
                                { trackActionsViewModel.downloadAll(detail.tracks) }
                            } else null,
                            downloadState = downloadAllState(detail.tracks.map { it.id }, downloadedTrackIds, downloadingTrackIds + queuedTrackIds)
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                                .background(VintTheme.colors.page)
                        ) {
                            Spacer(Modifier.height(Spacing.sm))
                            detail.tracks.forEachIndexed { index, track ->
                                TrackCard(
                                    title = track.title,
                                    artist = track.artist,
                                    thumbnailUrl = track.albumImageUrl,
                                    isActive = playbackState.isActive(track.id),
                                    isPlaying = playbackState.isPlaying(track.id),
                                    onClick = {
                                        playbackState.notifyPlaying(detail.title)
                                        onTrackSelected(track, detail.tracks.drop(index + 1))
                                    },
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
                            Spacer(Modifier.height(100.dp))
                        }
                    }
                }
            }
        }

        FloatingBackButton(
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart).zIndex(1f)
        )
        if (uiState is PlaylistUiState.Success) {
            FloatingCircleButton(
                onClick = viewModel::toggleSave,
                modifier = Modifier.align(Alignment.TopEnd).zIndex(1f)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isSaved) DsR.string.action_remove_from_library else DsR.string.action_save_to_library
                    ),
                    tint = if (isSaved) VintTheme.colors.accentLight else Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }

    selectedTrack?.let { track ->
        TrackOptionsBottomSheet(
            isFavorite = track.id in favoriteTrackIds,
            isDownloaded = track.id in downloadedTrackIds,
            isDownloading = downloadingTrackIds.contains(track.id),
            isCurrentlyPlaying = playbackState.isActive(track.id),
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

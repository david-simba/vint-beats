package com.davidsimba.vintbeats.feature.album.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.davidsimba.vintbeats.feature.album.ui.components.AlbumTrackItem
import com.davidsimba.vintbeats.core.ui.AddToPlaylistController
import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import com.davidsimba.vintbeats.core.common.QueueController
import com.davidsimba.vintbeats.core.ui.TrackActionsViewModel
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionAppBar
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionHeader
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackOptionsBottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.collection.rememberScrollAppBarAlpha
import com.davidsimba.vintbeats.feature.album.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    onBack: () -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onPlayAlbum: (List<Track>) -> Unit,
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: AlbumViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()
    val favoriteTrackIds by trackActionsViewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val queuedTrackIds by trackActionsViewModel.queuedTrackIds.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()

    val appBarAlpha = rememberScrollAppBarAlpha(lazyListState)
    val albumTitle = (uiState as? AlbumUiState.Success)?.album?.title.orEmpty()

    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    val isOnline = LocalIsOnline.current
    LaunchedEffect(isOnline) {
        if (isOnline && uiState is AlbumUiState.Error) viewModel.loadAlbum()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is AlbumUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = VintTheme.colors.muted
                )
            }

            is AlbumUiState.Error -> {
                if (!isOnline) {
                    NoConnectionState(onRetry = viewModel::loadAlbum)
                } else {
                    Text(
                        text = state.message,
                        color = VintTheme.colors.ink,
                        modifier = Modifier.align(Alignment.Center).padding(Spacing.xxl)
                    )
                }
            }

            is AlbumUiState.Success -> {
                val trackIds = state.album.tracks.map { it.id }
                LazyColumn(state = lazyListState, modifier = Modifier.fillMaxSize().background(VintTheme.colors.page)) {
                    item {
                        CollectionHeader(
                            title = state.album.title,
                            subtitle = buildString {
                                append(state.album.artist)
                                if (!state.album.year.isNullOrBlank()) append("  •  ${state.album.year}")
                            }.ifBlank { null },
                            imageUrl = state.album.thumbnailUrl,
                            placeholderIcon = Icons.Rounded.Album,
                            isPlaying = playbackState.isPlayingFrom(trackIds),
                            onPlayAll = if (state.album.tracks.isNotEmpty()) {
                                {
                                    playbackState.notifyPlaying(state.album.title)
                                    viewModel.notifyPlayed()
                                    onPlayAlbum(state.album.tracks)
                                }
                            } else null,
                            onShuffle = if (state.album.tracks.isNotEmpty()) {
                                {
                                    playbackState.notifyPlaying(state.album.title)
                                    viewModel.notifyPlayed()
                                    onPlayAlbum(state.album.tracks.shuffled())
                                }
                            } else null,
                            onDownloadAll = if (state.album.tracks.isNotEmpty()) {
                                { trackActionsViewModel.downloadAll(state.album.tracks) }
                            } else null,
                            downloadState = downloadAllState(trackIds, downloadedTrackIds, downloadingTrackIds + queuedTrackIds)
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                                .background(VintTheme.colors.page)
                        ) {
                            if (state.album.tracks.isNotEmpty()) {
                                Spacer(Modifier.height(Spacing.sm))
                                state.album.tracks.forEachIndexed { index, track ->
                                    AlbumTrackItem(
                                        index = index + 1,
                                        track = track,
                                        onClick = {
                                            playbackState.notifyPlaying(state.album.title)
                                            viewModel.notifyPlayed()
                                            onTrackSelected(track, state.album.tracks.drop(index + 1))
                                        },
                                        onMenuClick = { selectedTrack = track }
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.album_no_tracks),
                                    color = VintTheme.colors.muted,
                                    fontSize = TextSize.md,
                                    modifier = Modifier.padding(Spacing.lg)
                                )
                            }
                            Spacer(Modifier.height(100.dp))
                        }
                    }
                }
            }
        }

        CollectionAppBar(
            title = albumTitle,
            alpha = appBarAlpha,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart).zIndex(1f),
            trailingContent = {
                if (uiState is AlbumUiState.Success) {
                    IconButton(onClick = viewModel::toggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isSaved) VintTheme.colors.accentLight else VintTheme.colors.ink,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        )
    }

    selectedTrack?.let { track ->
        TrackOptionsBottomSheet(
            isFavorite = track.id in favoriteTrackIds,
            isDownloaded = track.id in downloadedTrackIds,
            isDownloading = downloadingTrackIds.contains(track.id),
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

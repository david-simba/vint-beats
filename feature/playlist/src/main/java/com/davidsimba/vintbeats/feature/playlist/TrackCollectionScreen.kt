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

import com.davidsimba.vintbeats.core.common.CollectionStash
import com.davidsimba.vintbeats.core.common.CollectionIcon
import androidx.compose.material.icons.rounded.AutoAwesome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackCollectionScreen(
    collectionId: String,
    onBack: () -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val collection = remember(collectionId) { CollectionStash.get(collectionId) }
    // Sin colección (el proceso se reinició): no hay nada que mostrar.
    LaunchedEffect(collection) { if (collection == null) onBack() }
    if (collection == null) return

    val favoriteTrackIds by trackActionsViewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val queuedTrackIds by trackActionsViewModel.queuedTrackIds.collectAsStateWithLifecycle()
    var selectedTrack by remember { mutableStateOf<Track?>(null) }
    val tracks = collection.tracks
    val trackIds = remember(tracks) { tracks.map { it.id } }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient)) {
            item {
                CollectionHeader(
                    title = collection.title,
                    subtitle = collection.subtitle,
                    imageUrl = collection.imageUrl,
                    imageUrls = collection.imageUrls,
                    iconTint = if (collection.icon == CollectionIcon.ForYou) VintTheme.colors.accentLight else VintTheme.colors.ink,
                    placeholderIcon = if (collection.icon == CollectionIcon.ForYou) Icons.Rounded.AutoAwesome else Icons.Rounded.LibraryMusic,
                    isPlaying = playbackState.isPlayingFrom(trackIds),
                    onPlayAll = if (tracks.isNotEmpty()) {
                        {
                            playbackState.notifyPlaying(collection.title)
                            onPlayAll(tracks)
                        }
                    } else null,
                    onShuffle = if (tracks.isNotEmpty()) {
                        {
                            playbackState.notifyPlaying(collection.title)
                            onPlayAll(tracks.shuffled())
                        }
                    } else null,
                    onDownloadAll = if (tracks.isNotEmpty()) {
                        { trackActionsViewModel.downloadAll(tracks) }
                    } else null,
                    downloadState = downloadAllState(trackIds, downloadedTrackIds, downloadingTrackIds + queuedTrackIds),
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Spacer(Modifier.height(Spacing.sm))
                    tracks.forEachIndexed { index, track ->
                        TrackCard(
                            title = track.title,
                            artist = track.artist,
                            thumbnailUrl = track.albumImageUrl,
                            isActive = playbackState.isActive(track.id),
                            isPlaying = playbackState.isPlaying(track.id),
                            onClick = {
                                playbackState.notifyPlaying(collection.title)
                                onTrackSelected(track, tracks.drop(index + 1))
                            },
                            trailingContent = {
                                IconButton(onClick = { selectedTrack = track }, modifier = Modifier.size(36.dp)) {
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
        FloatingBackButton(onBack = onBack, modifier = Modifier.align(Alignment.TopStart).zIndex(1f))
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

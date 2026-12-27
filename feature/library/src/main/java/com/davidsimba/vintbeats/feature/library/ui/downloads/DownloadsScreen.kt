package com.davidsimba.vintbeats.feature.library.ui.downloads

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.designsystem.R as DsR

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
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Queue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HeartBroken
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
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheetMenuItem
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionAppBar
import com.davidsimba.vintbeats.core.designsystem.components.collection.CollectionHeader
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackCard
import com.davidsimba.vintbeats.core.designsystem.components.collection.rememberScrollAppBarAlpha
import com.davidsimba.vintbeats.feature.library.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    onBack: () -> Unit,
    onTrackClick: (Int, List<SavedTrack>) -> Unit,
    onPlayAll: (List<SavedTrack>) -> Unit = {},
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: DownloadsViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val downloadProgress by trackActionsViewModel.downloadProgress.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val appBarAlpha = rememberScrollAppBarAlpha(lazyListState)

    var selectedTrack by remember { mutableStateOf<SavedTrack?>(null) }

    val completedDownloads = downloads.filter { !it.isDownloading }
    val subtitle = if (completedDownloads.isEmpty()) stringResource(R.string.downloads_empty_short)
                   else stringResource(R.string.downloads_count, completedDownloads.size)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient)
        ) {
            item {
                CollectionHeader(
                    title = stringResource(DsR.string.downloads_title),
                    subtitle = subtitle,
                    imageUrl = null,
                    placeholderIcon = Icons.Rounded.Download,
                    isPlaying = playbackState.isPlayingFrom(completedDownloads.map { it.trackId }),
                    onPlayAll = if (completedDownloads.isNotEmpty()) {
                        { onPlayAll(completedDownloads) }
                    } else null,
                    onShuffle = if (completedDownloads.isNotEmpty()) {
                        { onPlayAll(completedDownloads.shuffled()) }
                    } else null,
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                ) {
                    if (downloads.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.downloads_empty),
                                color = VintTheme.colors.muted,
                                fontSize = TextSize.md
                            )
                        }
                    } else {
                        Spacer(Modifier.height(Spacing.sm))
                        downloads.forEach { track ->
                            TrackCard(
                                title = track.trackTitle,
                                artist = track.subtitle(),
                                thumbnailUrl = track.trackThumbnailUrl,
                                isActive = playbackState.isActive(track.trackId),
                                isPlaying = playbackState.isPlaying(track.trackId),
                                isDownloading = track.isDownloading,
                                downloadProgress = if (track.isDownloading) downloadProgress[track.trackId] else null,
                                onClick = if (track.isDownloading) null else ({ onTrackClick(track.id, downloads.filter { !it.isDownloading }) }),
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
            title = stringResource(DsR.string.downloads_title),
            alpha = appBarAlpha,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopStart).zIndex(1f)
        )
    }

    selectedTrack?.let { savedTrack ->
        val track = savedTrack.toTrack()
        BottomSheet(onDismiss = { selectedTrack = null }) {
            BottomSheetMenuItem(
                label = stringResource(
                    if (savedTrack.isFavorite) DsR.string.action_remove_favorite
                    else DsR.string.action_add_favorite
                ),
                icon = if (savedTrack.isFavorite) Icons.Rounded.HeartBroken else Icons.Rounded.FavoriteBorder,
                onClick = {
                    trackActionsViewModel.toggleFavorite(track)
                    selectedTrack = null
                }
            )
            BottomSheetMenuItem(
                label = stringResource(DsR.string.action_add_to_playlist),
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                onClick = {
                    AddToPlaylistController.pendingTrack = track
                    selectedTrack = null
                    onNavigateToAddToPlaylist()
                }
            )
            if (!playbackState.isActive(savedTrack.trackId)) {
                BottomSheetMenuItem(
                    label = stringResource(DsR.string.action_add_to_queue),
                    icon = Icons.Rounded.Queue,
                    onClick = {
                        QueueController.addToQueue(track)
                        selectedTrack = null
                    }
                )
            }
            BottomSheetMenuItem(
                label = stringResource(R.string.action_remove_download),
                icon = Icons.Rounded.DeleteOutline,
                onClick = {
                    viewModel.deleteDownload(savedTrack.id)
                    selectedTrack = null
                }
            )
        }
    }
}

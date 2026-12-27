package com.davidsimba.vintbeats.feature.library.ui.userplaylist

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.ui.downloadAllState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackOptionsBottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.buttons.ActionButton
import com.davidsimba.vintbeats.core.designsystem.components.feedback.AlertDialog
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackCard
import com.davidsimba.vintbeats.core.designsystem.components.collection.rememberScrollAppBarAlpha
import com.davidsimba.vintbeats.core.designsystem.theme.VintageOrangeLight
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.feature.library.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPlaylistScreen(
    onBack: () -> Unit,
    onTrackClick: (Int, List<SavedTrack>) -> Unit,
    onPlayAll: (List<SavedTrack>) -> Unit,
    onAddSongsClick: () -> Unit,
    onEditClick: () -> Unit,
    onEditInfoClick: () -> Unit,
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: UserPlaylistViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val isDeleted by viewModel.isDeleted.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val queuedTrackIds by trackActionsViewModel.queuedTrackIds.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    val appBarAlpha = rememberScrollAppBarAlpha(lazyListState)

    var showOptionsSheet by remember { mutableStateOf(false) }
    var showDeleteAlert by remember { mutableStateOf(false) }
    var selectedTrack by remember { mutableStateOf<SavedTrack?>(null) }

    LaunchedEffect(isDeleted) {
        if (isDeleted) onBack()
    }

    val title = playlist?.name ?: ""
    val subtitle = when {
        playlist == null -> ""
        playlist!!.tracks.isEmpty() -> stringResource(R.string.playlist_empty_short)
        else -> stringResource(DsR.string.playlist_count, playlist!!.tracks.size)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize().background(VintTheme.colors.pageGradient),
        ) {
            item {
                val coverUri = playlist?.coverImagePath?.let { "file://$it" }
                CollectionHeader(
                    title = title,
                    subtitle = subtitle,
                    imageUrl = coverUri,
                    imageUrls = playlist?.tracks?.mapNotNull { it.trackThumbnailUrl }?.take(4).orEmpty(),
                    placeholderIcon = Icons.Rounded.LibraryMusic,
                    iconTint = VintageOrangeLight,
                    isPlaying = playbackState.isPlayingFrom(playlist?.tracks?.map { it.trackId } ?: emptyList()),
                    onPlayAll = if (playlist?.tracks?.isNotEmpty() == true) {
                        {
                            playbackState.notifyPlaying(title)
                            onPlayAll(playlist!!.tracks)
                        }
                    } else null,
                    onShuffle = if (playlist?.tracks?.isNotEmpty() == true) {
                        {
                            playbackState.notifyPlaying(title)
                            onPlayAll(playlist!!.tracks.shuffled())
                        }
                    } else null,
                    onDownloadAll = if (playlist?.tracks?.isNotEmpty() == true) {
                        { trackActionsViewModel.downloadAll(playlist!!.tracks.map { it.toTrack() }) }
                    } else null,
                    downloadState = downloadAllState(playlist?.tracks?.map { it.trackId }.orEmpty(), downloadedTrackIds, downloadingTrackIds + queuedTrackIds),
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                        .background(VintTheme.colors.page),
                ) {
                    if (playlist?.tracks.isNullOrEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = VintTheme.colors.mutedDeep,
                                modifier = Modifier.size(48.dp),
                            )
                            ActionButton(
                                label = stringResource(R.string.action_add_songs),
                                icon = Icons.Rounded.Add,
                                onClick = onAddSongsClick,
                            )
                        }
                    } else {
                        Spacer(Modifier.height(Spacing.md))
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.lg),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            ActionButton(
                                label = stringResource(R.string.action_add_songs),
                                icon = Icons.Rounded.Add,
                                onClick = onAddSongsClick,
                            )
                            ActionButton(
                                label = stringResource(R.string.action_edit_playlist),
                                icon = Icons.Rounded.Edit,
                                onClick = onEditClick,
                            )
                        }
                        Spacer(Modifier.height(Spacing.sm))
                        playlist!!.tracks.forEach { track ->
                            TrackCard(
                                title = track.trackTitle,
                                artist = track.subtitle(),
                                thumbnailUrl = track.trackThumbnailUrl,
                                isActive = playbackState.isActive(track.trackId),
                                isPlaying = playbackState.isPlaying(track.trackId),
                                onClick = {
                                    playbackState.notifyPlaying(title)
                                    onTrackClick(track.id, playlist!!.tracks)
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
            trailingContent = {
                IconButton(onClick = { showOptionsSheet = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = null,
                        tint = VintTheme.colors.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        )
    }

    if (showOptionsSheet) {
        BottomSheet(onDismiss = { showOptionsSheet = false }) {
            BottomSheetMenuItem(
                label = stringResource(R.string.action_edit_info),
                icon = Icons.Rounded.Edit,
                onClick = {
                    showOptionsSheet = false
                    onEditInfoClick()
                }
            )
            BottomSheetMenuItem(
                label = stringResource(R.string.action_delete_playlist),
                icon = Icons.Rounded.DeleteOutline,
                onClick = {
                    showOptionsSheet = false
                    showDeleteAlert = true
                }
            )
        }
    }

    selectedTrack?.let { savedTrack ->
        val track = savedTrack.toTrack()
        TrackOptionsBottomSheet(
            isFavorite = savedTrack.isFavorite,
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

    if (showDeleteAlert) {
        AlertDialog(
            title = stringResource(R.string.alert_delete_playlist_title),
            message = stringResource(R.string.alert_delete_playlist_message),
            confirmLabel = stringResource(R.string.action_delete),
            dismissLabel = stringResource(R.string.action_cancel),
            confirmColor = VintTheme.colors.accentLight,
            onConfirm = {
                showDeleteAlert = false
                viewModel.deletePlaylist()
            },
            onDismiss = { showDeleteAlert = false }
        )
    }
}

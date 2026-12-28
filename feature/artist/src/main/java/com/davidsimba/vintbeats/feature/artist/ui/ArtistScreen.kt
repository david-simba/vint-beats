package com.davidsimba.vintbeats.feature.artist.ui

import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.core.common.TrackCollection
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.components.feedback.LocalIsOnline
import com.davidsimba.vintbeats.core.designsystem.components.feedback.NoConnectionState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.artist.ui.components.ArtistDiscographySection
import com.davidsimba.vintbeats.feature.artist.ui.components.ArtistListenSection
import com.davidsimba.vintbeats.feature.artist.ui.components.ArtistTop5Section
import com.davidsimba.vintbeats.feature.artist.ui.components.ArtistHeader
import com.davidsimba.vintbeats.feature.artist.ui.components.ArtistScreenSkeleton
import com.davidsimba.vintbeats.core.ui.AddToPlaylistController
import com.davidsimba.vintbeats.core.common.QueueController
import com.davidsimba.vintbeats.core.ui.TrackActionsViewModel
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackOptionsBottomSheet
import com.davidsimba.vintbeats.core.common.toHighRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistScreen(
    onBack: () -> Unit,
    onTrackSelected: (Track) -> Unit,
    onPlayMixTrack: (Track, List<Track>) -> Unit = { _, _ -> },
    onMixPlaylistSelected: (playlistId: String) -> Unit = {},
    /** Abre una lista ya cargada (radio, "Lo mejor de…") en su propia pantalla. */
    onOpenCollection: (TrackCollection) -> Unit = {},
    onPlayArtist: (List<Track>) -> Unit,
    onAlbumSelected: (Album) -> Unit,
    onSeeAllDiscography: (browseId: String, initialTab: String) -> Unit = { _, _ -> },
    onNavigateToAddToPlaylist: () -> Unit = {},
    playbackState: CollectionPlaybackState = CollectionPlaybackState(),
    viewModel: ArtistViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoadingPlay by viewModel.isLoadingPlay.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()
    val favoriteTrackIds by trackActionsViewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val downloadedTrackIds by trackActionsViewModel.downloadedTrackIds.collectAsStateWithLifecycle()
    val downloadingTrackIds by trackActionsViewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()

    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    val isOnline = LocalIsOnline.current
    LaunchedEffect(isOnline) {
        if (isOnline && uiState is ArtistUiState.Error) viewModel.loadArtist()
    }

    Box(modifier = Modifier.fillMaxSize().background(VintTheme.colors.page)) {
        when (val state = uiState) {
            is ArtistUiState.Loading -> {
                ArtistScreenSkeleton(onBack = onBack, modifier = Modifier.fillMaxSize())
            }

            is ArtistUiState.Error -> {
                if (!isOnline) {
                    NoConnectionState(onRetry = viewModel::loadArtist)
                } else {
                    Text(
                        text = state.message,
                        color = VintTheme.colors.ink,
                        modifier = Modifier.align(Alignment.Center).padding(Spacing.xxl)
                    )
                }
            }

            is ArtistUiState.Success -> {
                LazyColumn(state = lazyListState, modifier = Modifier.fillMaxSize().background(VintTheme.colors.page)) {
                    item {
                        ArtistHeader(
                            name = state.artist.name,
                            imageUrl = state.artist.thumbnailUrl.toHighRes(),
                            isFollowing = isSaved,
                            onBack = onBack,
                            onToggleFollow = viewModel::toggleSave,
                            onPlay = {
                                if (state.topTracks.isNotEmpty() && !isLoadingPlay) {
                                    viewModel.loadPlayQueue { tracks -> onPlayArtist(tracks) }
                                }
                            },
                        )
                    }
                    if (state.topTracks.isNotEmpty()) {
                        item {
                            ArtistTop5Section(
                                artistName = state.artist.name,
                                tracks = state.topTracks,
                                onTrackClick = onTrackSelected,
                                onTrackMenuClick = { selectedTrack = it },
                                modifier = Modifier.padding(top = Spacing.xxxl),
                                playbackState = playbackState,
                            )
                        }
                    }
                    if (state.albums.isNotEmpty() || state.singles.isNotEmpty() || state.singlesLoading) {
                        item {
                            ArtistDiscographySection(
                                albums = state.albums,
                                singles = state.singles,
                                singlesLoading = state.singlesLoading,
                                onAlbumClick = onAlbumSelected,
                                onSeeAll = { tab -> onSeeAllDiscography(state.artist.id, tab) },
                                modifier = Modifier.padding(top = Spacing.xxxl),
                            )
                        }
                    }
                    if (state.mix != null || state.radio != null || state.mixLoading || state.radioLoading) {
                        item {
                            val mixTitle = "${stringResource(DsR.string.mix_this_is)} ${state.artist.name}"
                            val radioTitle = stringResource(DsR.string.collection_radio_title, state.artist.name)
                            val mixCount = stringResource(DsR.string.playlist_count, state.mix?.tracks?.size ?: 0)
                            val radioCount = stringResource(DsR.string.playlist_count, state.radio?.tracks?.size ?: 0)
                            ArtistListenSection(
                                artist = state.artist,
                                mix = state.mix,
                                mixThumbnailUrl = state.mix?.thumbnailUrl.toHighRes(),
                                radio = state.radio,
                                mixLoading = state.mixLoading,
                                radioLoading = state.radioLoading,
                                onMixClick = {
                                    val mix = state.mix ?: return@ArtistListenSection
                                    val mixPlaylistId = mix.playlistId
                                    if (mixPlaylistId != null) {
                                        onMixPlaylistSelected(mixPlaylistId)
                                    } else if (mix.tracks.isNotEmpty()) {
                                        onOpenCollection(
                                            TrackCollection(
                                                id = "mix_${state.artist.id}",
                                                title = mixTitle,
                                                subtitle = mixCount,
                                                imageUrl = mix.thumbnailUrl.toHighRes(),
                                                tracks = mix.tracks,
                                            )
                                        )
                                    }
                                },
                                onRadioClick = {
                                    val radio = state.radio ?: return@ArtistListenSection
                                    if (radio.tracks.isNotEmpty()) {
                                        onOpenCollection(
                                            TrackCollection(
                                                id = "radio_${state.artist.id}",
                                                title = radioTitle,
                                                subtitle = radioCount,
                                                imageUrl = null,
                                                imageUrls = radio.artistImages,
                                                tracks = radio.tracks,
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.padding(top = Spacing.xxxl),
                            )
                        }
                    }
                    // Espacio para que el mini player y la barra no tapen la última sección.
                    item { Spacer(Modifier.height(120.dp)) }
                }
            }
        }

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

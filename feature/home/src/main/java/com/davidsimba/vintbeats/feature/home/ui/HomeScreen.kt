package com.davidsimba.vintbeats.feature.home.ui

import com.davidsimba.vintbeats.core.common.CollectionIcon
import com.davidsimba.vintbeats.core.common.TrackCollection
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.home.domain.ArtistRadioItem
import com.davidsimba.vintbeats.feature.home.domain.QuickAccessItem
import com.davidsimba.vintbeats.feature.home.ui.components.ArtistRadioSection
import com.davidsimba.vintbeats.feature.home.ui.components.ArtistsSection
import com.davidsimba.vintbeats.feature.home.ui.components.BestOfArtistsSection
import com.davidsimba.vintbeats.feature.home.ui.components.ArtistRadioSkeleton
import com.davidsimba.vintbeats.feature.home.ui.components.HomeHeader
import com.davidsimba.vintbeats.feature.home.ui.components.HomeSectionSkeleton
import com.davidsimba.vintbeats.feature.home.ui.components.HomeTrackOptionsSheet
import com.davidsimba.vintbeats.feature.home.ui.components.PlaylistSection
import com.davidsimba.vintbeats.feature.home.ui.components.isFansSection
import com.davidsimba.vintbeats.feature.home.ui.components.OfflineSection
import com.davidsimba.vintbeats.feature.home.ui.components.QuickMixSection
import com.davidsimba.vintbeats.feature.home.ui.components.QuickMixSkeleton
import com.davidsimba.vintbeats.feature.home.ui.components.RecentAlbumsSection
import com.davidsimba.vintbeats.feature.home.ui.components.QuickAccessSection
import com.davidsimba.vintbeats.core.ui.TrackActionsViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import com.davidsimba.vintbeats.feature.home.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    playingTrackId: String? = null,
    isTrackPlaying: Boolean = false,
    onTrackSelected: (Track, List<Track>) -> Unit = { _, _ -> },
    onPlaylistSelected: (id: String, thumbnailUrl: String?, artistId: String?, artistName: String?) -> Unit = { _, _, _, _ -> },
    onAlbumSelected: (id: String) -> Unit = {},
    onRadioSelected: (ArtistRadioItem) -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {},
    onNavigateToAddToPlaylist: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onArtistClick: (artistId: String) -> Unit = {},
    onQuickMixClick: (TrackCollection) -> Unit = {},
    onDownloadsClick: () -> Unit = {},
    onRecentlyListenedClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    trackActionsViewModel: TrackActionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val needsOnboarding by viewModel.needsOnboarding.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val hasUpdate by viewModel.hasUpdate.collectAsStateWithLifecycle()
    val photoPath by viewModel.photoPath.collectAsStateWithLifecycle()
    val photoVersion by viewModel.photoVersion.collectAsStateWithLifecycle()
    val avatarRobot by viewModel.avatarRobot.collectAsStateWithLifecycle()
    val quickAccess by viewModel.quickAccess.collectAsStateWithLifecycle()
    val recentAlbums by viewModel.recentAlbums.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val offlineLists by viewModel.offlineLists.collectAsStateWithLifecycle()

    val openPlaylist: (String, String?, String?, String?) -> Unit = { id, thumbnailUrl, artistId, artistName ->
        viewModel.recordPlaylist(id, thumbnailUrl, artistId, artistName)
        onPlaylistSelected(id, thumbnailUrl, artistId, artistName)
    }

    var selectedTrack by remember { mutableStateOf<Track?>(null) }

    LaunchedEffect(Unit) {
        val needsIt = viewModel.needsOnboarding.filterNotNull().first()
        if (needsIt && viewModel.tryConsumeOnboardingNavigation()) {
            onNavigateToOnboarding()
        }
    }
    // También al volver el internet: completa lo que no pudo cargar sin conexión.
    LaunchedEffect(needsOnboarding, isOnline) {
        if (needsOnboarding == false) viewModel.loadFeed()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VintTheme.colors.page)
            .statusBarsPadding()
    ) {
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item { HomeHeader(
                            userName = userName,
                            photoPath = photoPath,
                            photoVersion = photoVersion,
                            avatarRobot = avatarRobot,
                            onProfileClick = onProfileClick,
                            showUpdateDot = hasUpdate,
                        ) }
                    item { QuickMixSkeleton() }
                    item { HomeSectionSkeleton() }
                    item { ArtistRadioSkeleton() }
                    item { HomeSectionSkeleton() }
                }
            }

            is HomeUiState.Empty -> {
                Text(
                    text = stringResource(R.string.home_empty),
                    color = VintTheme.colors.muted,
                    fontSize = TextSize.md,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(Spacing.xxxl)
                )
            }

            is HomeUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item { HomeHeader(
                            userName = userName,
                            photoPath = photoPath,
                            photoVersion = photoVersion,
                            avatarRobot = avatarRobot,
                            onProfileClick = onProfileClick,
                            showUpdateDot = hasUpdate,
                        ) }

                    item(key = "accesos_rapidos") {
                        QuickAccessSection(
                            items = quickAccess,
                            onItemClick = { item ->
                                when (item) {
                                    is QuickAccessItem.Favorites -> onFavoritesClick()
                                    is QuickAccessItem.Album -> onAlbumSelected(item.albumId)
                                    is QuickAccessItem.Playlist ->
                                        openPlaylist(item.playlistId, item.thumbnailUrl, item.artistId, item.artistName)
                                    is QuickAccessItem.Track -> onTrackSelected(
                                        Track(
                                            id = item.trackId,
                                            title = item.title,
                                            artist = item.artist,
                                            albumImageUrl = item.thumbnailUrl,
                                            previewUrl = null,
                                            durationText = "",
                                        ),
                                        emptyList(),
                                    )
                                }
                            },
                        )
                    }

                    // Solo sin internet: debajo de los accesos rápidos y encima de "Para ti".
                    if (!isOnline) {
                        item(key = "disponible_sin_conexion") {
                            OfflineSection(
                                downloaded = offlineLists.downloaded,
                                cached = offlineLists.cached,
                                onDownloadsClick = onDownloadsClick,
                                onRecentlyListenedClick = onRecentlyListenedClick,
                                isOnline = isOnline,
                                onPlay = { list ->
                                    list.firstOrNull()?.let { onTrackSelected(it, list.drop(1)) }
                                },
                            )
                        }
                    }

                    item {
                        if (state.quickMix.isNotEmpty()) {
                            val forYouTitle = stringResource(R.string.home_seleccion_rapida)
                            val forYouCount = stringResource(com.davidsimba.vintbeats.core.designsystem.R.string.playlist_count, state.quickMix.size)
                            QuickMixSection(
                                tracks = state.quickMix,
                                onTrackSelected = onTrackSelected,
                                onMenuClick = { selectedTrack = it },
                                playingTrackId = playingTrackId,
                                isTrackPlaying = isTrackPlaying,
                                onSeeAllClick = {
                                    onQuickMixClick(
                                        TrackCollection(
                                            id = "for_you",
                                            title = forYouTitle,
                                            subtitle = forYouCount,
                                            imageUrl = null,
                                            tracks = state.quickMix,
                                            icon = CollectionIcon.ForYou,
                                        )
                                    )
                                },
                            )
                        } else if (state.loading.quickMix) {
                            QuickMixSkeleton()
                        }
                    }

                    val primary = state.sections.firstOrNull { it.isPrimary }
                    val fans = state.sections.firstOrNull { !it.isPrimary && isFansSection(it.title) }
                    val others = state.sections.filter { !it.isPrimary && it != fans }

                    primary?.let { section ->
                        item(key = section.title) {
                            BestOfArtistsSection(
                                artists = section.playlists,
                                onPlaylistSelected = openPlaylist,
                            )
                        }
                    }
                    if (fans != null) {
                        item(key = fans.title) {
                            PlaylistSection(section = fans, onPlaylistSelected = openPlaylist)
                        }
                    } else if (state.loading.sections) {
                        item(key = "skeleton_fans") { HomeSectionSkeleton() }
                    }
                    if (recentAlbums.isNotEmpty()) {
                        item(key = "albumes_recientes") {
                            RecentAlbumsSection(
                                albums = recentAlbums,
                                onAlbumClick = { album -> onAlbumSelected(album.albumId) }
                            )
                        }
                    }
                    primary?.let { section ->
                        item(key = "tus_artistas") {
                            ArtistsSection(
                                artists = section.playlists,
                                onArtistClick = onArtistClick,
                            )
                        }
                    }
                    if (state.artistRadios.isNotEmpty()) {
                        item(key = "radio") {
                            ArtistRadioSection(
                                radios = state.artistRadios,
                                onRadioSelected = onRadioSelected,
                            )
                        }
                    } else if (state.loading.radios) {
                        item(key = "skeleton_radio") { ArtistRadioSkeleton() }
                    }
                    if (others.isEmpty() && state.loading.sections) {
                        item(key = "skeleton_descubre") { HomeSectionSkeleton() }
                    }
                    others.forEach { section ->
                        item(key = section.title) {
                            PlaylistSection(section = section, onPlaylistSelected = openPlaylist)
                        }
                    }
                }
            }
        }
    }

    selectedTrack?.let { track ->
        HomeTrackOptionsSheet(
            track = track,
            playingTrackId = playingTrackId,
            onDismiss = { selectedTrack = null },
            onNavigateToAddToPlaylist = onNavigateToAddToPlaylist,
            trackActionsViewModel = trackActionsViewModel,
        )
    }
}

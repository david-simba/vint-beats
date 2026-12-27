package com.davidsimba.vintbeats.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Group
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.davidsimba.vintbeats.feature.player.R as PlayerR
import com.davidsimba.vintbeats.feature.player.ui.components.MiniPlayerLive
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.R
import com.davidsimba.vintbeats.core.common.SnackbarController
import com.davidsimba.vintbeats.core.common.SnackbarEvent
import com.davidsimba.vintbeats.core.designsystem.components.feedback.SnackbarPosition
import com.davidsimba.vintbeats.core.designsystem.components.feedback.LocalIsOnline
import com.davidsimba.vintbeats.core.designsystem.components.feedback.Snackbar
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.davidsimba.vintbeats.feature.album.ui.AlbumScreen
import com.davidsimba.vintbeats.feature.artist.ui.ArtistDiscographyScreen
import com.davidsimba.vintbeats.feature.artist.ui.ArtistScreen
import com.davidsimba.vintbeats.feature.profile.ui.AboutScreen
import com.davidsimba.vintbeats.feature.profile.ui.EditProfileScreen
import com.davidsimba.vintbeats.dj.DjPhase
import com.davidsimba.vintbeats.dj.DjScreen
import com.davidsimba.vintbeats.dj.DjViewModel
import com.davidsimba.vintbeats.feature.profile.ui.ProfileScreen
import com.davidsimba.vintbeats.feature.profile.ui.StatsScreen
import com.davidsimba.vintbeats.feature.profile.ui.PrivacyScreen
import com.davidsimba.vintbeats.feature.profile.ui.ReportProblemScreen
import com.davidsimba.vintbeats.feature.profile.ui.ShareAppScreen
import com.davidsimba.vintbeats.feature.profile.ui.TermsScreen
import com.davidsimba.vintbeats.feature.library.ui.addsongs.AddSongsScreen
import com.davidsimba.vintbeats.feature.library.ui.addtoplaylist.AddToPlaylistScreen
import com.davidsimba.vintbeats.feature.onboarding.ui.OnboardingScreen
import com.davidsimba.vintbeats.feature.library.ui.editplaylist.EditPlaylistScreen
import com.davidsimba.vintbeats.feature.library.ui.createplaylist.CreatePlaylistScreen
import com.davidsimba.vintbeats.feature.library.ui.downloads.DownloadsScreen
import com.davidsimba.vintbeats.feature.library.ui.importer.ImportPlaylistScreen
import com.davidsimba.vintbeats.feature.library.ui.offline.OfflineScreen
import com.davidsimba.vintbeats.feature.library.ui.favorites.FavoritesScreen
import com.davidsimba.vintbeats.feature.library.ui.library.LibraryScreen
import com.davidsimba.vintbeats.feature.library.ui.userplaylist.UserPlaylistScreen
import com.davidsimba.vintbeats.feature.home.ui.HomeScreen
import com.davidsimba.vintbeats.feature.home.ui.QuickMixScreen
import com.davidsimba.vintbeats.feature.player.ui.PlaybackViewModel
import com.davidsimba.vintbeats.player.playSaved
import com.davidsimba.vintbeats.core.ui.AddToPlaylistController
import com.davidsimba.vintbeats.feature.player.ui.PlayerScreen
import com.davidsimba.vintbeats.feature.player.ui.PlayerState
import com.davidsimba.vintbeats.feature.player.ui.PlayingFrom
import com.davidsimba.vintbeats.core.ui.CollectionPlaybackState
import com.davidsimba.vintbeats.feature.playlist.PlaylistScreen
import com.davidsimba.vintbeats.feature.search.ui.SearchActiveScreen
import com.davidsimba.vintbeats.feature.search.ui.SearchScreen
import com.davidsimba.vintbeats.feature.search.ui.SearchViewModel
import com.davidsimba.vintbeats.feature.player.ui.components.MiniPlayer
import com.davidsimba.vintbeats.feature.player.ui.JamScreen
import com.davidsimba.vintbeats.core.designsystem.components.background.Background
import com.davidsimba.vintbeats.navigation.navbar.BottomNavBar
import com.davidsimba.vintbeats.core.common.CollectionStash
import com.davidsimba.vintbeats.core.common.TrackCollection
import com.davidsimba.vintbeats.feature.playlist.TrackCollectionScreen
import kotlin.time.Duration.Companion.milliseconds
import com.davidsimba.vintbeats.core.designsystem.R as DsR

private val bottomNavRoutes = setOf(
    Screen.Home.route,
    Screen.QuickMix.route,
    Screen.Search.route,
    Screen.SearchActive.route,
    Screen.Library.route,
    Screen.Dj.route,
    Screen.Jam.route,
    Screen.Artist.route,
    Screen.ArtistDiscography.route,
    Screen.Album.route,
    Screen.Playlist.route,
    Screen.Collection.route,
    Screen.Favorites.route,
    Screen.Downloads.route,
    Screen.Offline.route,
    Screen.UserPlaylist.route,
    Screen.AddSongs.route,
    Screen.EditPlaylist.route,
    Screen.AddToPlaylist.route,
)

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    pendingNavRoute: String? = null,
    onPendingNavHandled: () -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(pendingNavRoute) {
        if (pendingNavRoute != null) {
            navController.navigate(pendingNavRoute) { launchSingleTop = true }
            onPendingNavHandled()
        }
    }
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    var snackbarEvent by remember { mutableStateOf<SnackbarEvent?>(null) }
    val downloadStartedMsg = stringResource(R.string.download_started)
    val downloadSuccessMsg = stringResource(R.string.download_success)
    val downloadErrorMsg = stringResource(R.string.download_error)

    // Avisa al perder y al recuperar la conexión (no al abrir la app).
    val isOnline = LocalIsOnline.current
    var wasOnline by remember { mutableStateOf(isOnline) }
    LaunchedEffect(isOnline) {
        if (isOnline != wasOnline) {
            SnackbarController.emit(if (isOnline) SnackbarEvent.BackOnline else SnackbarEvent.WentOffline)
            wasOnline = isOnline
        }
    }
    val offlineMsg = stringResource(DsR.string.snackbar_offline)
    val backOnlineMsg = stringResource(DsR.string.snackbar_back_online)
    val unavailableOfflineMsg = stringResource(DsR.string.snackbar_unavailable_offline)

    LaunchedEffect(Unit) {
        SnackbarController.events.collect { event ->
            snackbarEvent = event
            delay(3000.milliseconds)
            snackbarEvent = null
        }
    }

    val playbackViewModel: PlaybackViewModel = hiltViewModel()
    val djViewModel: DjViewModel = hiltViewModel()
    val djState by djViewModel.state.collectAsStateWithLifecycle()
    // Con el DJ al aire se oculta el mini player (la pantalla del DJ ocupa su espacio); la barra inferior se queda.
    val djLive = djState.phase == DjPhase.Live
    // En una sala manda la cola compartida: el DJ se apaga.
    val jam by playbackViewModel.jam.collectAsStateWithLifecycle()
    LaunchedEffect(jam != null) { if (jam != null) djViewModel.stop() }
    val djImmersive = currentRoute == Screen.Dj.route && djState.phase != DjPhase.Idle
    val showBottomBar = currentRoute in bottomNavRoutes
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val playbackState by playbackViewModel.playerState.collectAsStateWithLifecycle()
    val queue by playbackViewModel.queue.collectAsStateWithLifecycle()
    val history by playbackViewModel.history.collectAsStateWithLifecycle()
    val nextTrack = queue.firstOrNull()
    val previousTrack = history.lastOrNull()
    val isFavorite by playbackViewModel.isFavorite.collectAsStateWithLifecycle()
    val playingTrackId by playbackViewModel.currentlyPlayingTrackId.collectAsStateWithLifecycle()
    val isTrackPlaying = playbackState is PlayerState.Playing
    val playingFrom by playbackViewModel.playingFrom.collectAsStateWithLifecycle()

    val hasActivePlayback = currentTrack != null
    val showMiniPlayer = hasActivePlayback && currentRoute != Screen.Player.route && currentRoute != Screen.Profile.route && currentRoute != Screen.Stats.route && currentRoute != Screen.EditProfile.route && currentRoute != Screen.ImportPlaylist.route && currentRoute != Screen.About.route && currentRoute != Screen.Terms.route && currentRoute != Screen.Privacy.route && currentRoute != Screen.ShareApp.route && currentRoute != Screen.ReportProblem.route && currentRoute != Screen.CreatePlaylist.route &&
        !djImmersive &&
        // La sala ya muestra lo que suena con sus controles.
        !(jam != null && currentRoute == Screen.Jam.route)

    val miniTitle: String? = currentTrack?.title
    val miniArtist: String = currentTrack?.artist ?: ""
    val miniThumbnail: String? = currentTrack?.albumImageUrl

    val jamAddedMsg = stringResource(R.string.jam_added)
    val jamAlreadyPlayingMsg = stringResource(R.string.jam_already_playing)
    val jamNotAllowedMsg = stringResource(R.string.jam_not_allowed)
    val jamFailedMsg = stringResource(R.string.jam_failed)
    val jamEndedMsg = stringResource(R.string.jam_ended)

    val openTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
        }
    }
    val djSubtitle = stringResource(PlayerR.string.mini_player_dj_subtitle)
    val djOpenDescription = stringResource(PlayerR.string.mini_player_dj_open)
    val jamSubtitle = stringResource(PlayerR.string.jam_top_bar, jam?.members?.coerceAtLeast(1) ?: 1)
    val jamOpenDescription = stringResource(PlayerR.string.jam_title)
    val djPainter = painterResource(DsR.drawable.ic_vint_logo)
    val jamPainter = rememberVectorPainter(Icons.Rounded.Group)

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            val positionMs by playbackViewModel.positionMs.collectAsStateWithLifecycle()
            val durationMs by playbackViewModel.durationMs.collectAsStateWithLifecycle()
            Column(modifier = if (!showBottomBar && currentRoute != Screen.Player.route) Modifier.navigationBarsPadding() else Modifier) {
                if (showMiniPlayer && miniTitle != null) {
                    MiniPlayer(
                        title = miniTitle,
                        artist = miniArtist,
                        thumbnailUrl = miniThumbnail,
                        playerState = playbackState,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        nextTrack = nextTrack,
                        previousTrack = previousTrack,
                        isFavorite = isFavorite,
                        onToggleFavorite = playbackViewModel::toggleFavorite,
                        onTogglePlayPause = playbackViewModel::togglePlayPause,
                        onSkipNext = playbackViewModel::skipToNext,
                        onSkipPrevious = playbackViewModel::skipToPrevious,
                        live = when {
                            jam != null -> MiniPlayerLive(jamSubtitle, jamPainter, jamOpenDescription) { openTab(Screen.Jam.route) }
                            djLive -> MiniPlayerLive(djSubtitle, djPainter, djOpenDescription) {
                                navController.navigate(Screen.Dj.route) { launchSingleTop = true }
                            }
                            else -> null
                        },
                        onTap = {
                            // Con el DJ al aire el mini player lleva a la pantalla del DJ, no al reproductor normal.
                            // En una sala lleva a la pantalla del Jam.
                            if (jam != null) {
                                openTab(Screen.Jam.route)
                            } else {
                                val route = if (djLive) Screen.Dj.route else Screen.Player.route
                                navController.navigate(route) { launchSingleTop = true }
                            }
                        }
                    )
                }
                if (showBottomBar) BottomNavBar(navController, djLive = djLive)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Background(modifier = Modifier.fillMaxSize())
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
            ) {
                composable(
                    route = Screen.Home.route,
                    popEnterTransition = { fadeIn(animationSpec = tween(180)) }
                ) {
                    HomeScreen(
                        playingTrackId = playingTrackId,
                        isTrackPlaying = isTrackPlaying,
                        onTrackSelected = { track, queue ->
                            playbackViewModel.setPlayingFrom(null)
                            playbackViewModel.playTrack(track, newQueue = queue)
                        },
                        onPlaylistSelected = { id, thumbnailUrl, artistId, artistName ->
                            navController.navigate(Screen.Playlist.route(id, thumbnailUrl, artistId, artistName))
                        },
                        onAlbumSelected = { id ->
                            navController.navigate(Screen.Album.route(id))
                        },
                        onRadioSelected = { radio ->
                            if (radio.tracks.isNotEmpty()) {
                                val id = CollectionStash.put(
                                    TrackCollection(
                                        id = "radio_${radio.artistId}",
                                        title = context.getString(DsR.string.collection_radio_title, radio.artistName),
                                        subtitle = context.getString(DsR.string.playlist_count, radio.tracks.size),
                                        imageUrl = null,
                                        imageUrls = radio.artistImages,
                                        tracks = radio.tracks,
                                    )
                                )
                                navController.navigate(Screen.Collection.route(id))
                            }
                        },
                        onNavigateToOnboarding = {
                            navController.navigate(Screen.Onboarding.route) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        onFavoritesClick = { navController.navigate(Screen.Favorites.route) },
                        onQuickMixClick = { navController.navigate(Screen.QuickMix.route) },
                        onDownloadsClick = { navController.navigate(Screen.Downloads.route) },
                        onRecentlyListenedClick = { navController.navigate(Screen.Offline.route) },
                        onProfileClick = { navController.navigate(Screen.Profile.route) { launchSingleTop = true } },
                        onArtistClick = { id -> navController.navigate(Screen.Artist.route(id)) }
                    )
                }
                composable(route = Screen.QuickMix.route) {
                    val homeEntry = remember(it) { navController.getBackStackEntry(Screen.Home.route) }
                    QuickMixScreen(
                        playingTrackId = playingTrackId,
                        onBack = { navController.popBackStack() },
                        onTrackSelected = { track, queue ->
                            playbackViewModel.setPlayingFrom(null)
                            playbackViewModel.playTrack(track, newQueue = queue)
                        },
                        onNavigateToAddToPlaylist = { navController.navigate(Screen.AddToPlaylist.route) },
                        viewModel = hiltViewModel(homeEntry),
                    )
                }
                composable(
                    route = Screen.Onboarding.route,
                    enterTransition = { slideInVertically(animationSpec = tween(300), initialOffsetY = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutVertically(animationSpec = tween(300), targetOffsetY = { it }) }
                ) {
                    OnboardingScreen(
                        onDone = { navController.popBackStack() },
                        onOpenTerms = { navController.navigate(Screen.Terms.route) },
                        onOpenPrivacy = { navController.navigate(Screen.Privacy.route) },
                    )
                }
                navigation(
                    startDestination = Screen.Search.route,
                    route = "search_graph"
                ) {
                    composable(
                        route = Screen.Search.route,
                        popEnterTransition = { fadeIn(animationSpec = tween(120)) },
                        popExitTransition = { fadeOut(animationSpec = tween(180)) }
                    ) { entry ->
                        val parentEntry = remember(entry) {
                            navController.getBackStackEntry("search_graph")
                        }
                        val viewModel: SearchViewModel = hiltViewModel(parentEntry)
                        SearchScreen(
                            onSearchTap = {
                                navController.navigate(Screen.SearchActive.route) {
                                    launchSingleTop = true
                                }
                            },
                            onPlaylistSelected = { playlist ->
                                navController.navigate(Screen.Playlist.route(playlist.id))
                            },
                            viewModel = viewModel
                        )
                    }
                    composable(
                        route = Screen.SearchActive.route,
                        enterTransition = { fadeIn(animationSpec = tween(120)) },
                        exitTransition = { ExitTransition.None },
                        popEnterTransition = { EnterTransition.None },
                        popExitTransition = { ExitTransition.None }
                    ) { entry ->
                        val parentEntry = remember(entry) {
                            navController.getBackStackEntry("search_graph")
                        }
                        val viewModel: SearchViewModel = hiltViewModel(parentEntry)
                        SearchActiveScreen(
                            onBack = {
                                viewModel.onQueryChange("")
                                navController.popBackStack()
                            },
                            onTrackSelected = { track ->
                                playbackViewModel.setPlayingFrom(null)
                                playbackViewModel.playTrack(track)
                            },
                            onArtistSelected = { artist ->
                                navController.navigate(Screen.Artist.route(artist.id))
                            },
                            onAlbumSelected = { album ->
                                navController.navigate(Screen.Album.route(album.id))
                            },
                            viewModel = viewModel
                        )
                    }
                }
                composable(
                    route = Screen.Artist.route,
                    arguments = listOf(navArgument("browseId") { type = NavType.StringType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    ArtistScreen(
                        onBack = { navController.popBackStack() },
                        onTrackSelected = { track ->
                            playbackViewModel.setPlayingFrom(null)
                            playbackViewModel.playTrack(track)
                        },
                        onPlayMixTrack = { track, queue ->
                            playbackViewModel.setPlayingFrom(null)
                            playbackViewModel.playTrack(track, newQueue = queue)
                        },
                        onOpenCollection = { collection ->
                            navController.navigate(Screen.Collection.route(CollectionStash.put(collection)))
                        },
                        onMixPlaylistSelected = { playlistId ->
                            navController.navigate(Screen.Playlist.route(playlistId))
                        },
                        onPlayArtist = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.setPlayingFrom(null)
                                playbackViewModel.playTrack(tracks.first(), newQueue = tracks.drop(1))
                            }
                        },
                        onAlbumSelected = { album ->
                            navController.navigate(Screen.Album.route(album.id))
                        },
                        onSeeAllDiscography = { browseId, tab ->
                            navController.navigate(Screen.ArtistDiscography.route(browseId, tab))
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        }
                    )
                }
                composable(
                    route = Screen.ArtistDiscography.route,
                    arguments = listOf(
                        navArgument("browseId") { type = NavType.StringType },
                        navArgument("tab") { type = NavType.StringType; defaultValue = "albums" },
                    ),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    ArtistDiscographyScreen(
                        onBack = { navController.popBackStack() },
                        onAlbumSelected = { album ->
                            navController.navigate(Screen.Album.route(album.id))
                        },
                    )
                }
                composable(
                    route = Screen.Album.route,
                    arguments = listOf(navArgument("browseId") { type = NavType.StringType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: ""
                    AlbumScreen(
                        onBack = { navController.popBackStack() },
                        onTrackSelected = { track, queue ->
                            playbackViewModel.playTrack(track, newQueue = queue)
                        },
                        onPlayAlbum = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.playTrack(tracks.first(), newQueue = tracks.drop(1))
                            }
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, Screen.Album.route(browseId)))
                            }
                        ),
                    )
                }
                composable(
                    route = Screen.Player.route,
                    enterTransition = { slideInVertically(animationSpec = tween(200), initialOffsetY = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutVertically(animationSpec = tween(200), targetOffsetY = { it }) }
                ) {
                    val playingFrom by playbackViewModel.playingFrom.collectAsStateWithLifecycle()
                    PlayerScreen(
                        onBack = { navController.popBackStack() },
                        onArtistSelected = { browseId ->
                            navController.navigate(Screen.Artist.route(browseId))
                        },
                        onAddToPlaylist = { track ->
                            AddToPlaylistController.pendingTrack = track
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        onPlayingFromClick = playingFrom?.route?.let { route ->
                            { navController.navigate(route) { launchSingleTop = true } }
                        },
                        viewModel = playbackViewModel,
                        onOpenJam = {
                            navController.popBackStack()
                            navController.navigate(Screen.Jam.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(
                    route = Screen.Collection.route,
                    arguments = listOf(navArgument("collectionId") { type = NavType.StringType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) { backStackEntry ->
                    val collectionId = backStackEntry.arguments?.getString("collectionId") ?: ""
                    val collectionRoute = Screen.Collection.route(collectionId)
                    TrackCollectionScreen(
                        collectionId = collectionId,
                        onBack = { navController.popBackStack() },
                        onTrackSelected = { track, queue ->
                            playbackViewModel.playTrack(track, newQueue = queue.filter { it.id != track.id })
                        },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.playTrack(tracks.first(), newQueue = tracks.drop(1))
                            }
                        },
                        onNavigateToAddToPlaylist = { navController.navigate(Screen.AddToPlaylist.route) },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, collectionRoute))
                            }
                        ),
                    )
                }
                composable(
                    route = Screen.Playlist.route,
                    arguments = listOf(
                        navArgument("playlistId") { type = NavType.StringType },
                        navArgument("thumbnailUrl") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("artistId") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("artistName") { type = NavType.StringType; nullable = true; defaultValue = null },
                    ),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) { backStackEntry ->
                    val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""
                    val thumbnailUrl = backStackEntry.arguments?.getString("thumbnailUrl")
                    val artistId = backStackEntry.arguments?.getString("artistId")
                    val artistName = backStackEntry.arguments?.getString("artistName")
                    val playlistRoute = Screen.Playlist.route(playlistId, thumbnailUrl, artistId, artistName)
                    PlaylistScreen(
                        onBack = { navController.popBackStack() },
                        onTrackSelected = { track, queue ->
                            playbackViewModel.playTrack(track, newQueue = queue.filter { it.id != track.id })
                        },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.playTrack(tracks.first(), newQueue = tracks.drop(1))
                            }
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, playlistRoute))
                            }
                        ),
                    )
                }
                composable(
                    route = Screen.Library.route,
                    popExitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    LibraryScreen(
                        onFavoritesClick = { navController.navigate(Screen.Favorites.route) },
                        onDownloadsClick = { navController.navigate(Screen.Downloads.route) },
                        onPlaylistClick = { id -> navController.navigate(Screen.UserPlaylist.route(id)) },
                        onCreatePlaylistClick = { navController.navigate(Screen.CreatePlaylist.route) },
                        onAlbumClick = { id -> navController.navigate(Screen.Album.route(id)) },
                        onSavedMixClick = { mix ->
                            navController.navigate(Screen.Playlist.route(mix.playlistId, mix.thumbnailUrl, mix.artistId, mix.artistName))
                        },
                        onArtistClick = { id -> navController.navigate(Screen.Artist.route(id)) },
                    )
                }
                composable(
                    route = Screen.CreatePlaylist.route,
                    arguments = listOf(navArgument("playlistId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) },
                ) { backStackEntry ->
                    val editId = backStackEntry.arguments?.getInt("playlistId")?.takeIf { it != -1 }
                    CreatePlaylistScreen(
                        onBack = { navController.popBackStack() },
                        onCreated = { playlistId ->
                            if (editId != null) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(Screen.UserPlaylist.route(playlistId)) {
                                    popUpTo(Screen.CreatePlaylist.route()) { inclusive = true }
                                }
                            }
                        },
                    )
                }
                composable(
                    route = Screen.UserPlaylist.route,
                    arguments = listOf(navArgument("playlistId") { type = NavType.IntType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) },
                ) {
                    val playlistId = it.arguments?.getInt("playlistId") ?: return@composable
                    UserPlaylistScreen(
                        onBack = { navController.popBackStack() },
                        onTrackClick = { id, queue -> playbackViewModel.playSaved(id, queue) },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.playSaved(tracks.first().id, tracks)
                            }
                        },
                        onAddSongsClick = { navController.navigate(Screen.AddSongs.route(playlistId)) },
                        onEditClick = { navController.navigate(Screen.EditPlaylist.route(playlistId)) },
                        onEditInfoClick = { navController.navigate(Screen.CreatePlaylist.route(playlistId)) },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            playingFromRoute = playingFrom?.route,
                            thisRoute = Screen.UserPlaylist.route(playlistId),
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, Screen.UserPlaylist.route(playlistId)))
                            }
                        ),
                    )
                }
                composable(
                    route = Screen.EditPlaylist.route,
                    arguments = listOf(navArgument("playlistId") { type = NavType.IntType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    EditPlaylistScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.AddSongs.route,
                    arguments = listOf(navArgument("playlistId") { type = NavType.IntType }),
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    AddSongsScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.AddToPlaylist.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    AddToPlaylistScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.Downloads.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    val downloadsLabel = stringResource(DsR.string.downloads_title)
                    DownloadsScreen(
                        onBack = { navController.popBackStack() },
                        onTrackClick = { id, queue ->
                            playbackViewModel.setPlayingFrom(PlayingFrom(downloadsLabel, Screen.Downloads.route))
                            playbackViewModel.playSaved(id, queue)
                        },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.setPlayingFrom(PlayingFrom(downloadsLabel, Screen.Downloads.route))
                                playbackViewModel.playSaved(tracks.first().id, tracks)
                            }
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            playingFromRoute = playingFrom?.route,
                            thisRoute = Screen.Downloads.route,
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, Screen.Downloads.route))
                            }
                        ),
                    )
                }
                composable(
                    route = Screen.Offline.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    val offlineLabel = stringResource(DsR.string.offline_recent_title)
                    val offlineState = CollectionPlaybackState(
                        playingTrackId = playingTrackId,
                        isTrackPlaying = isTrackPlaying,
                        playingFromRoute = playingFrom?.route,
                        thisRoute = Screen.Offline.route,
                        onSetPlayingFrom = { name ->
                            playbackViewModel.setPlayingFrom(PlayingFrom(name, Screen.Offline.route))
                        }
                    )
                    OfflineScreen(
                        onBack = { navController.popBackStack() },
                        onTrackClick = { track, queue ->
                            playbackViewModel.setPlayingFrom(PlayingFrom(offlineLabel, Screen.Offline.route))
                            playbackViewModel.playTrack(track, newQueue = queue.filter { it.id != track.id })
                        },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.setPlayingFrom(PlayingFrom(offlineLabel, Screen.Offline.route))
                                playbackViewModel.playTrack(tracks.first(), newQueue = tracks.drop(1))
                            }
                        },
                        playbackState = offlineState,
                    )
                }
                composable(
                    route = Screen.Dj.route,
                    enterTransition = { fadeIn(animationSpec = tween(180)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                    popExitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    DjScreen(
                        djViewModel = djViewModel,
                        playbackViewModel = playbackViewModel,
                        onOpenPlayer = { navController.navigate(Screen.Player.route) { launchSingleTop = true } },
                    )
                }
                composable(route = Screen.Jam.route) {
                    JamScreen(
                        viewModel = playbackViewModel,
                        onAddSongs = { openTab(Screen.Search.route) },
                        onOpenPlayer = { navController.navigate(Screen.Player.route) { launchSingleTop = true } },
                    )
                }
                composable(
                    route = Screen.Profile.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(260), initialOffsetX = { -it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(260), targetOffsetX = { -it }) }
                ) {
                    ProfileScreen(
                        onBack = { navController.popBackStack() },
                        onNavigateToEdit = { navController.navigate(Screen.EditProfile.route) },
                        onNavigateToAbout = { navController.navigate(Screen.About.route) },
                        onNavigateToTerms = { navController.navigate(Screen.Terms.route) },
                        onNavigateToPrivacy = { navController.navigate(Screen.Privacy.route) },
                        onNavigateToShare = { navController.navigate(Screen.ShareApp.route) },
                        onNavigateToReport = { navController.navigate(Screen.ReportProblem.route) },
                        onNavigateToImport = { navController.navigate(Screen.ImportPlaylist.route) },
                        onNavigateToStats = { navController.navigate(Screen.Stats.route) },
                    )
                }
                composable(
                    route = Screen.Stats.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    StatsScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.ImportPlaylist.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    ImportPlaylistScreen(
                        onBack = { navController.popBackStack() },
                        onOpenPlaylist = { id ->
                            navController.navigate(Screen.UserPlaylist.route(id)) {
                                popUpTo(Screen.ImportPlaylist.route) { inclusive = true }
                            }
                        },
                    )
                }
                composable(
                    route = Screen.EditProfile.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    EditProfileScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.About.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    AboutScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.Privacy.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    PrivacyScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.ShareApp.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    ShareAppScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.ReportProblem.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    ReportProblemScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.Terms.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    TermsScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.Favorites.route,
                    enterTransition = { slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it }) },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { slideOutHorizontally(animationSpec = tween(220), targetOffsetX = { it }) }
                ) {
                    val favoritesLabel = stringResource(DsR.string.favorites_title)
                    FavoritesScreen(
                        onBack = { navController.popBackStack() },
                        onTrackClick = { id, queue ->
                            playbackViewModel.setPlayingFrom(PlayingFrom(favoritesLabel, Screen.Favorites.route))
                            playbackViewModel.playSaved(id, queue)
                        },
                        onPlayAll = { tracks ->
                            if (tracks.isNotEmpty()) {
                                playbackViewModel.setPlayingFrom(PlayingFrom(favoritesLabel, Screen.Favorites.route))
                                playbackViewModel.playSaved(tracks.first().id, tracks)
                            }
                        },
                        onNavigateToAddToPlaylist = {
                            navController.navigate(Screen.AddToPlaylist.route)
                        },
                        playbackState = CollectionPlaybackState(
                            playingTrackId = playingTrackId,
                            isTrackPlaying = isTrackPlaying,
                            playingFromRoute = playingFrom?.route,
                            thisRoute = Screen.Favorites.route,
                            onSetPlayingFrom = { name ->
                                playbackViewModel.setPlayingFrom(PlayingFrom(name, Screen.Favorites.route))
                            }
                        ),
                    )
                }
            }

            Snackbar(
                message = when (snackbarEvent) {
                    is SnackbarEvent.DownloadStarted -> downloadStartedMsg
                    is SnackbarEvent.DownloadSuccess -> downloadSuccessMsg
                    is SnackbarEvent.DownloadError -> downloadErrorMsg
                    is SnackbarEvent.WentOffline -> offlineMsg
                    is SnackbarEvent.BackOnline -> backOnlineMsg
                    is SnackbarEvent.TrackUnavailableOffline -> unavailableOfflineMsg
                    is SnackbarEvent.JamAdded -> jamAddedMsg
                    is SnackbarEvent.JamAlreadyPlaying -> jamAlreadyPlayingMsg
                    is SnackbarEvent.JamNotAllowed -> jamNotAllowedMsg
                    is SnackbarEvent.JamFailed -> jamFailedMsg
                    is SnackbarEvent.JamEnded -> jamEndedMsg
                    null -> ""
                },
                icon = when (snackbarEvent) {
                    is SnackbarEvent.DownloadSuccess, is SnackbarEvent.BackOnline -> Icons.Rounded.CheckCircle
                    is SnackbarEvent.WentOffline, is SnackbarEvent.TrackUnavailableOffline -> Icons.Rounded.CloudOff
                    else -> Icons.Rounded.Download
                },
                visible = snackbarEvent != null,
                position = SnackbarPosition.TOP,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

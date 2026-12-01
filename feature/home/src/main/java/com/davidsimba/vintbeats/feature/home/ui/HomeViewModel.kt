package com.davidsimba.vintbeats.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.network.ArtistInput
import com.davidsimba.vintbeats.core.network.BackendService
import com.davidsimba.vintbeats.core.common.toHighRes
import com.davidsimba.vintbeats.feature.home.data.HomeFeedCache
import com.davidsimba.vintbeats.core.data.recent.RecentlyPlayedAlbumsRepository
import com.davidsimba.vintbeats.core.data.recent.RecentCollectionsRepository
import com.davidsimba.vintbeats.core.data.recent.RecentlyPlayedRepository
import com.davidsimba.vintbeats.feature.home.domain.ArtistRadioItem
import com.davidsimba.vintbeats.core.model.RecentAlbum
import com.davidsimba.vintbeats.core.model.RecentCollection
import com.davidsimba.vintbeats.core.model.RecentCollectionKind
import com.davidsimba.vintbeats.core.model.RecentTrack
import com.davidsimba.vintbeats.feature.home.domain.QuickAccessItem
import com.davidsimba.vintbeats.core.model.HomeSectionPlaylists
import com.davidsimba.vintbeats.core.model.PlaylistItem
import com.davidsimba.vintbeats.core.common.Connectivity
import com.davidsimba.vintbeats.core.data.library.OfflineLists
import com.davidsimba.vintbeats.core.data.library.OfflineTracksRepository
import com.davidsimba.vintbeats.core.data.library.SavedArtistRepository
import kotlinx.coroutines.Job
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Qué partes del feed siguen esperando respuesta de la red. */
data class FeedLoading(
    val quickMix: Boolean = false,
    val sections: Boolean = false,
    val radios: Boolean = false,
)

sealed interface HomeUiState {
    object Loading : HomeUiState
    object Empty : HomeUiState
    data class Success(
        val quickMix: List<Track>,
        val sections: List<HomeSectionPlaylists>,
        val artistRadios: List<ArtistRadioItem>,
        val loading: FeedLoading = FeedLoading(),
    ) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val artistRepository: SavedArtistRepository,
    private val backendService: BackendService,
    private val homeFeedCache: HomeFeedCache,
    private val recentCollectionsRepository: RecentCollectionsRepository,
    private val recentlyPlayedRepository: RecentlyPlayedRepository,
    private val recentlyPlayedAlbumsRepository: RecentlyPlayedAlbumsRepository,
    private val connectivity: Connectivity,
    appUpdates: com.davidsimba.vintbeats.core.data.update.AppUpdateRepository,
    offlineTracksRepository: OfflineTracksRepository,
    onboardingPreferences: OnboardingPreferences,
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = connectivity.isOnline

    /** Descargadas y escuchadas hace poco: alimentan la sección "Disponible sin conexión" del Inicio. */
    val offlineLists: StateFlow<OfflineLists> = offlineTracksRepository.lists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OfflineLists())

    private var feedJob: Job? = null

    private val _quickMix = MutableStateFlow<List<Track>>(emptyList())
    private val _paraPlaylists = MutableStateFlow<List<PlaylistItem>>(emptyList())
    private val _extraSections = MutableStateFlow<List<HomeSectionPlaylists>>(emptyList())
    private val _initialLoad = MutableStateFlow(true)
    private val _artistRadios = MutableStateFlow<List<ArtistRadioItem>>(emptyList())
    private val _feedLoading = MutableStateFlow(FeedLoading())

    private data class Feed(
        val mix: List<Track>,
        val para: List<PlaylistItem>,
        val extra: List<HomeSectionPlaylists>,
        val initial: Boolean,
        val radios: List<ArtistRadioItem>,
    )

    val uiState: StateFlow<HomeUiState> = combine(
        combine(_quickMix, _paraPlaylists, _extraSections, _initialLoad, _artistRadios, ::Feed),
        _feedLoading,
    ) { (mix, para, extra, loading, radios), feedLoading ->
        val sections = buildList {
            if (para.isNotEmpty()) add(HomeSectionPlaylists("Artistas que escuchas", para, isPrimary = true))
            addAll(extra)
        }
        when {
            loading -> HomeUiState.Loading
            mix.isEmpty() && sections.isEmpty() -> HomeUiState.Empty
            else -> HomeUiState.Success(mix, sections, radios, feedLoading)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState.Loading)

    val hasUpdate: StateFlow<Boolean> = appUpdates.hasUpdate

    val needsOnboarding: StateFlow<Boolean?> = onboardingPreferences.isComplete
        .map { !it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var onboardingNavigationConsumed = false

    fun tryConsumeOnboardingNavigation(): Boolean {
        if (onboardingNavigationConsumed) return false
        onboardingNavigationConsumed = true
        return true
    }

    val photoPath: StateFlow<String?> = onboardingPreferences.photoUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val avatarRobot: StateFlow<String> = onboardingPreferences.avatarRobot
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "bip")

    val photoVersion: StateFlow<Long> = onboardingPreferences.photoVersion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val userName: StateFlow<String> = onboardingPreferences.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val recentAlbums: StateFlow<List<RecentAlbum>> = recentlyPlayedAlbumsRepository.getRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val recentTracks: StateFlow<List<RecentTrack>> = recentlyPlayedRepository.getRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val recentCollections: StateFlow<List<RecentCollection>> = recentCollectionsRepository.getRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** "Canciones que te gustan" primero; luego álbumes, canciones y playlists recientes, intercalados y sin duplicados. */
    val quickAccess: StateFlow<List<QuickAccessItem>> = combine(recentAlbums, recentTracks, recentCollections) { albums, tracks, collections ->
        val albumItems = albums.map { QuickAccessItem.Album(it.albumId, it.title, it.thumbnailUrl) }
        val playlistItems = collections.filter { it.kind == RecentCollectionKind.PLAYLIST }.map {
            QuickAccessItem.Playlist(it.collectionId, it.title, it.thumbnailUrl, it.artistId, it.artistName)
        }
        val trackItems = tracks.map { QuickAccessItem.Track(it.trackId, it.title, it.artist, it.thumbnailUrl) }
        val lists = listOf<List<QuickAccessItem>>(albumItems, trackItems, playlistItems)
        val interleaved = (0 until lists.maxOf { it.size }).flatMap { i -> lists.mapNotNull { it.getOrNull(i) } }
        (listOf(QuickAccessItem.Favorites) + interleaved).distinctBy { it.key }.take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(QuickAccessItem.Favorites))

    fun recordPlaylist(id: String, thumbnailUrl: String?, artistId: String?, artistName: String?) {
        val known = _paraPlaylists.value.firstOrNull { it.id == id }
            ?: _extraSections.value.flatMap { it.playlists }.firstOrNull { it.id == id }
        val title = artistName ?: known?.title ?: return
        viewModelScope.launch {
            recentCollectionsRepository.save(RecentCollectionKind.PLAYLIST, id, title, thumbnailUrl, artistId, artistName)
        }
    }

    /** Carga el feed. Se vuelve a llamar al recuperar internet para completar lo que faltó. */
    fun loadFeed() {
        if (feedJob?.isActive == true) return
        if (_quickMix.value.isNotEmpty() && _extraSections.value.isNotEmpty() && _artistRadios.value.isNotEmpty()) return
        feedJob = viewModelScope.launch {
            _initialLoad.value = true

            val artists = artistRepository.getSavedArtists().first()
            if (artists.isEmpty()) {
                _initialLoad.value = false
                return@launch
            }

            // Para ti: instant from local DB, no network needed
            _paraPlaylists.value = artists.map { artist ->
                PlaylistItem(
                    id = artist.artistId,
                    title = artist.name,
                    subtitle = "",
                    thumbnailUrl = artist.thumbnailUrl.toHighRes(),
                    artistId = artist.artistId,
                    artistName = artist.name,
                )
            }
            _initialLoad.value = false

            // Restore from cache if data is from today
            val cached = homeFeedCache.get(allowStale = !connectivity.isOnline.value)
            if (cached != null) {
                if (cached.quickMix.isNotEmpty()) _quickMix.value = cached.quickMix
                if (cached.extraSections.isNotEmpty()) _extraSections.value = cached.extraSections
                if (cached.artistRadios.isNotEmpty()) _artistRadios.value = cached.artistRadios
                // Only a complete feed is final for the day: a part that failed earlier is requested again.
                val complete = cached.quickMix.isNotEmpty() &&
                    cached.extraSections.isNotEmpty() &&
                    cached.artistRadios.isNotEmpty()
                if (complete) return@launch
            }

            if (!connectivity.isOnline.value) return@launch

            // Fetch whatever is still missing (everything on a cache miss), updating the UI as each part completes
            val artistInputs = artists.map { ArtistInput(it.artistId, it.name, it.thumbnailUrl) }

            _feedLoading.value = FeedLoading(
                quickMix = _quickMix.value.isEmpty(),
                sections = _extraSections.value.isEmpty(),
                radios = _artistRadios.value.isEmpty(),
            )

            val mixDeferred = async {
                if (_quickMix.value.isNotEmpty()) return@async _quickMix.value
                try {
                    val mix = backendService.getQuickMix(artistInputs)
                    if (mix.isNotEmpty()) _quickMix.value = mix
                    mix
                } finally {
                    _feedLoading.update { it.copy(quickMix = false) }
                }
            }

            val extraDeferred = async {
                if (_extraSections.value.isNotEmpty()) return@async _extraSections.value
                try {
                    val extra = backendService
                        .getHomeFeedPlaylists(artistInputs)
                        .filter { !it.title.startsWith("Porque") }
                    if (extra.isNotEmpty()) _extraSections.value = extra
                    extra
                } finally {
                    _feedLoading.update { it.copy(sections = false) }
                }
            }

            // Las radios se piden en paralelo y cada una aparece en cuanto llega, en el orden de los artistas.
            val radiosDeferred = async {
                if (_artistRadios.value.isNotEmpty()) return@async _artistRadios.value
                try {
                    val order = artists.mapIndexed { i, a -> a.artistId to i }.toMap()
                    artists.map { artist ->
                        async {
                            backendService.getArtistRadio(artist.artistId)?.let { (images, tracks) ->
                                val item = ArtistRadioItem(artist.artistId, artist.name, images, tracks)
                                _artistRadios.update { (it + item).sortedBy { r -> order[r.artistId] ?: Int.MAX_VALUE } }
                            }
                        }
                    }.awaitAll()
                    _artistRadios.value
                } finally {
                    _feedLoading.update { it.copy(radios = false) }
                }
            }

            val mix = mixDeferred.await()
            val extra = extraDeferred.await()
            val radios = radiosDeferred.await()

            // Only cache if we got meaningful data (guards against offline first-run)
            if (mix.isNotEmpty() || extra.isNotEmpty()) {
                homeFeedCache.save(mix, extra, radios)
            }
        }
    }
}

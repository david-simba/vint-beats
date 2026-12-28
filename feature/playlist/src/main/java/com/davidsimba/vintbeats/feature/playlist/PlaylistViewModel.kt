package com.davidsimba.vintbeats.feature.playlist

import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import com.davidsimba.vintbeats.core.data.library.SavedMixRepository
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.network.BackendService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val backendService: BackendService,
    private val savedMixes: SavedMixRepository,
) : ViewModel() {

    private val playlistId: String = checkNotNull(savedStateHandle["playlistId"])
    private val navThumbnailUrl: String? = savedStateHandle["thumbnailUrl"]
    private val artistId: String? = savedStateHandle["artistId"]
    /** Si viene de "Lo mejor de…", el nombre del artista; la pantalla arma el título en el idioma del usuario. */
    val artistName: String? = savedStateHandle["artistName"]

    private val _uiState = MutableStateFlow<PlaylistUiState>(PlaylistUiState.Loading)
    val uiState: StateFlow<PlaylistUiState> = _uiState.asStateFlow()

    val isSaved: StateFlow<Boolean> = savedMixes.isSaved(playlistId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        load()
    }

    /** Guarda o quita el acceso en la biblioteca; lo guardado se vuelve a pedir al abrirlo, así se mantiene al día. */
    fun toggleSave() {
        val state = _uiState.value as? PlaylistUiState.Success ?: return
        viewModelScope.launch {
            if (isSaved.value) {
                savedMixes.unsave(playlistId)
            } else {
                savedMixes.save(playlistId, state.detail.title, state.detail.thumbnailUrl, artistId, artistName)
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = PlaylistUiState.Loading
            val detail = if (artistId != null && artistName != null) {
                backendService.getHomeMix(artistId, artistName)
            } else {
                backendService.getPlaylistDetail(playlistId)
            }
            _uiState.value = if (detail != null) {
                val overridden = detail.copy(
                    thumbnailUrl = navThumbnailUrl ?: detail.thumbnailUrl
                )
                PlaylistUiState.Success(overridden)
            } else PlaylistUiState.Error("Playlist not found")
        }
    }
}

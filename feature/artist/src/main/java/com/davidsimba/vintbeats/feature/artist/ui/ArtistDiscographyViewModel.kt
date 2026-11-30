package com.davidsimba.vintbeats.feature.artist.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.model.ArtistDiscography
import com.davidsimba.vintbeats.feature.artist.data.ArtistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DiscographyUiState {
    data object Loading : DiscographyUiState
    data class Success(val discography: ArtistDiscography) : DiscographyUiState
    data object Error : DiscographyUiState
}

@HiltViewModel
class ArtistDiscographyViewModel @Inject constructor(
    private val repository: ArtistRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val browseId: String = checkNotNull(savedStateHandle["browseId"])

    /** Pestaña con la que se abre la pantalla: "albums", "singles" o "eps". */
    val initialTab: String = savedStateHandle["tab"] ?: "albums"

    private val _uiState = MutableStateFlow<DiscographyUiState>(DiscographyUiState.Loading)
    val uiState: StateFlow<DiscographyUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = DiscographyUiState.Loading
            _uiState.value = runCatching { repository.getArtistDiscography(browseId) }
                .fold({ DiscographyUiState.Success(it) }, { DiscographyUiState.Error })
        }
    }
}

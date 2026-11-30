package com.davidsimba.vintbeats.feature.artist.ui

import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.core.model.Artist
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.model.ArtistMix
import com.davidsimba.vintbeats.core.model.ArtistRadio

sealed interface ArtistUiState {
    data object Loading : ArtistUiState
    data class Success(
        val artist: Artist,
        val topTracks: List<Track>,
        val songsBrowseId: String?,
        val albums: List<Album>,
        val mix: ArtistMix?,
        val radio: ArtistRadio?,
        /** El mix y la radio llegan después del resto de la página. */
        val singles: List<Album> = emptyList(),
        val singlesLoading: Boolean = false,
        val mixLoading: Boolean = false,
        val radioLoading: Boolean = false,
    ) : ArtistUiState
    data class Error(val message: String) : ArtistUiState
}

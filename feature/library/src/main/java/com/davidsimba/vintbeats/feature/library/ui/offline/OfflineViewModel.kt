package com.davidsimba.vintbeats.feature.library.ui.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.data.library.OfflineTracksRepository
import com.davidsimba.vintbeats.core.model.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class OfflineViewModel @Inject constructor(
    repository: OfflineTracksRepository,
) : ViewModel() {
    val tracks: StateFlow<List<Track>> = repository.tracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

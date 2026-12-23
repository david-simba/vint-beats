package com.davidsimba.vintbeats.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.data.stats.ArtistStat
import com.davidsimba.vintbeats.core.data.stats.ListeningStatsRepository
import com.davidsimba.vintbeats.core.data.stats.ListeningTotals
import com.davidsimba.vintbeats.core.data.stats.TrackStat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val stats: ListeningStatsRepository,
) : ViewModel() {

    val totals: StateFlow<ListeningTotals?> = stats.totals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val artists: StateFlow<List<ArtistStat>> = stats.topArtists(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tracks: StateFlow<List<TrackStat>> = stats.topTracks(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clear() {
        viewModelScope.launch { stats.clear() }
    }
}

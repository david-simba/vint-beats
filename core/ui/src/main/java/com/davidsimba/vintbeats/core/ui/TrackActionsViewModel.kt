package com.davidsimba.vintbeats.core.ui

import com.davidsimba.vintbeats.core.designsystem.components.collection.DownloadAllState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.data.library.TrackRepository
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.davidsimba.vintbeats.core.data.download.DownloadProgressStore
import com.davidsimba.vintbeats.core.data.download.DownloadScheduler

@HiltViewModel
class TrackActionsViewModel @Inject constructor(
    private val repository: TrackRepository,
    private val scheduler: DownloadScheduler,
    private val prefs: OnboardingPreferences,
    progressStore: DownloadProgressStore,
) : ViewModel() {

    val favoriteTrackIds: StateFlow<Set<String>> = repository.getFavoriteTracks()
        .map { tracks -> tracks.map { it.trackId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val downloadedTrackIds: StateFlow<Set<String>> = repository.getDownloadedTracks()
        .map { tracks -> tracks.filter { !it.audioFilePath.isNullOrEmpty() }.map { it.trackId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val downloadingTrackIds: StateFlow<Set<String>> = repository.getDownloadedTracks()
        .map { tracks -> tracks.filter { it.isDownloading }.map { it.trackId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val downloadProgress: StateFlow<Map<String, Float>> = progressStore.progress

    /** Canciones con una descarga en cola o en curso. */
    val queuedTrackIds: StateFlow<Set<String>> = scheduler.activeTrackIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    /** Descarga las canciones de [tracks] que aún no están en el teléfono ni en cola. */
    fun downloadAll(tracks: List<Track>) {
        val skip = downloadedTrackIds.value + queuedTrackIds.value + downloadingTrackIds.value
        scheduler.enqueueAll(tracks.filter { it.id !in skip })
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            val wasAlreadyFavorite = favoriteTrackIds.value.contains(track.id)
            repository.toggleFavorite(track)
            if (!wasAlreadyFavorite && prefs.autoDownloadFavorites.first()) {
                val alreadyDownloaded = repository.getTrackByVideoId(track.id)?.audioFilePath != null
                if (!alreadyDownloaded) downloadTrack(track)
            }
        }
    }

    fun downloadTrack(track: Track) {
        if (downloadingTrackIds.value.contains(track.id)) return
        scheduler.enqueue(track)
    }
}

/** Estado del botón "Descargar todo" de [trackIds], según lo descargado y lo que está en cola o bajando. */
fun downloadAllState(trackIds: List<String>, downloaded: Set<String>, busy: Set<String>): DownloadAllState {
    if (trackIds.isEmpty()) return DownloadAllState.Idle
    val done = trackIds.count { it in downloaded }
    return when {
        done == trackIds.size -> DownloadAllState.Done
        trackIds.any { it in busy } -> DownloadAllState.InProgress(done, trackIds.size)
        else -> DownloadAllState.Idle
    }
}

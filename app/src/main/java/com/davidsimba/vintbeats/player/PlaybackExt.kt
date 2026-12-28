package com.davidsimba.vintbeats.player

import com.davidsimba.vintbeats.core.model.SavedTrack
import com.davidsimba.vintbeats.core.model.toTrack
import com.davidsimba.vintbeats.feature.player.ui.PlaybackViewModel

fun PlaybackViewModel.playSaved(savedTrackId: Int, tracks: List<SavedTrack>) {
    val index = tracks.indexOfFirst { it.id == savedTrackId }
    if (index < 0) return
    playTrack(
        tracks[index].toTrack(),
        newQueue = tracks.drop(index + 1).map { it.toTrack() }
    )
}

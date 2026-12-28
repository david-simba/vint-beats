package com.davidsimba.vintbeats.player

import com.davidsimba.vintbeats.core.model.SavedTrack
import com.davidsimba.vintbeats.core.model.toTrack
import com.davidsimba.vintbeats.feature.player.ui.PlaybackViewModel

/**
 * Reproduce una canción de la biblioteca. El player solo entiende `Track`, así que
 * el host traduce aquí: [tracks] es el contexto (lista, playlist, descargas…) y la cola
 * son solo las canciones que vienen después de la elegida, en orden (nada se repite).
 */
fun PlaybackViewModel.playSaved(savedTrackId: Int, tracks: List<SavedTrack>) {
    val index = tracks.indexOfFirst { it.id == savedTrackId }
    if (index < 0) return
    playTrack(
        tracks[index].toTrack(),
        newQueue = tracks.drop(index + 1).map { it.toTrack() }
    )
}

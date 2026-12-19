package com.davidsimba.vintbeats.feature.player.contract

import com.davidsimba.vintbeats.core.model.JamCommand
import com.davidsimba.vintbeats.core.model.JamSnapshot
import com.davidsimba.vintbeats.core.model.Track
import kotlinx.coroutines.flow.Flow

/** Salas de escucha compartida. Las llamadas lanzan `JamNotFoundException` si la sala ya no existe. */
interface JamClient {
    suspend fun create(queue: List<Track>, index: Int, playing: Boolean, position: Double): JamSnapshot
    suspend fun read(id: String): JamSnapshot
    suspend fun send(id: String, command: JamCommand)
    fun events(id: String): Flow<JamSnapshot>

    /** Enlace para invitar: abre la sala en la web. */
    fun link(id: String): String
}

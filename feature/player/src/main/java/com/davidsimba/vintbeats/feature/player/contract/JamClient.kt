package com.davidsimba.vintbeats.feature.player.contract

import com.davidsimba.vintbeats.core.model.JamCommand
import com.davidsimba.vintbeats.core.model.JamSnapshot
import com.davidsimba.vintbeats.core.model.Track
import kotlinx.coroutines.flow.Flow

interface JamClient {
    suspend fun create(queue: List<Track>, index: Int, playing: Boolean, position: Double): JamSnapshot
    suspend fun read(id: String): JamSnapshot
    suspend fun send(id: String, command: JamCommand)
    fun events(id: String): Flow<JamSnapshot>

    fun link(id: String): String
}

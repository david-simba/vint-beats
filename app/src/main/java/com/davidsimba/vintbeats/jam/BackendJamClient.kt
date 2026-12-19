package com.davidsimba.vintbeats.jam

import com.davidsimba.vintbeats.core.model.JamCommand
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.network.JamService
import com.davidsimba.vintbeats.feature.player.contract.JamClient
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

private const val WEB_URL = "https://vint-music.vercel.app"

class BackendJamClient @Inject constructor(private val service: JamService) : JamClient {
    override suspend fun create(queue: List<Track>, index: Int, playing: Boolean, position: Double) =
        service.create(queue, index, playing, position)

    override suspend fun read(id: String) = service.read(id)

    override suspend fun send(id: String, command: JamCommand) = service.send(id, command)

    override fun events(id: String) = service.events(id)

    override fun link(id: String) = "$WEB_URL/jam/$id"
}

@Module
@InstallIn(SingletonComponent::class)
interface JamModule {
    @Binds
    fun bindJamClient(client: BackendJamClient): JamClient
}

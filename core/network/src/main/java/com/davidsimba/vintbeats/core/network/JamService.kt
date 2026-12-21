package com.davidsimba.vintbeats.core.network

import com.davidsimba.vintbeats.core.model.JamCommand
import com.davidsimba.vintbeats.core.model.JamNotFoundException
import com.davidsimba.vintbeats.core.model.JamSnapshot
import com.davidsimba.vintbeats.core.model.Track
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** Cliente del módulo `jam` de vint-backend: el mismo que usa la web. */
@Singleton
class JamService @Inject constructor(
    @Named("backend") private val client: OkHttpClient,
    @Named("backendUrl") private val baseUrl: String,
) {
    // El servidor exige las claves anulables (artistId, albumImageUrl) aunque vayan en null.
    private val gson = GsonBuilder().serializeNulls().create()

    // Identifica a este oyente: al reconectar, el servidor reemplaza su conexión y no cuenta a otro.
    private val listenerId = UUID.randomUUID().toString()

    // El servidor manda un latido cada 20 s: 45 s de silencio es una conexión muerta.
    private val streamClient by lazy { client.newBuilder().readTimeout(45, TimeUnit.SECONDS).build() }

    suspend fun create(queue: List<Track>, index: Int, playing: Boolean, position: Double): JamSnapshot =
        post("/jam", mapOf("queue" to queue.map { it.toWire() }, "index" to index, "playing" to playing, "position" to position))

    suspend fun read(id: String): JamSnapshot = withContext(Dispatchers.IO) {
        client.newCall(Request.Builder().url("$baseUrl/jam/$id").build()).execute().use { it.snapshot() }
    }

    suspend fun send(id: String, command: JamCommand) {
        val body: Map<String, Any> = when (command) {
            is JamCommand.Add -> mapOf("type" to "add", "track" to command.track.toWire(), "next" to command.next)
            is JamCommand.Jump -> buildMap {
                put("type", "jump")
                put("index", command.index)
                command.from?.let { put("from", it) }
            }
            is JamCommand.Pause -> mapOf("type" to "pause", "position" to command.position)
            is JamCommand.Resume -> mapOf("type" to "resume", "position" to command.position)
            is JamCommand.Seek -> mapOf("type" to "seek", "position" to command.position)
            is JamCommand.Remove -> mapOf("type" to "remove", "index" to command.index)
        }
        post("/jam/$id/commands", body)
    }

    /** Estados de la sala en vivo (SSE). Termina con error si se corta la conexión. */
    fun events(id: String): Flow<JamSnapshot> = callbackFlow {
        val call = streamClient.newCall(
            Request.Builder().url("$baseUrl/jam/$id/events?client=$listenerId").header("Accept", "text/event-stream").build()
        )
        launch(Dispatchers.IO) {
            try {
                call.execute().use { response ->
                    response.check()
                    val source = response.body!!.source()
                    while (true) {
                        val line = source.readUtf8Line() ?: break
                        // Los latidos empiezan por ":" y se ignoran.
                        if (line.startsWith("data: ")) send(parse(line.removePrefix("data: ")))
                    }
                }
                close(IOException("Jam stream closed"))
            } catch (e: Exception) {
                close(e)
            }
        }
        awaitClose { call.cancel() }
    }

    private suspend fun post(path: String, body: Any): JamSnapshot = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$baseUrl$path")
            .post(gson.toJson(body).toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(request).execute().use { it.snapshot() }
    }

    private fun Response.check() {
        if (code == 404) throw JamNotFoundException()
        if (!isSuccessful) throw IOException("HTTP $code")
    }

    private fun Response.snapshot(): JamSnapshot {
        check()
        return parse(body!!.string())
    }

    private fun parse(json: String): JamSnapshot {
        val wire = gson.fromJson(json, WireSnapshot::class.java)
        return JamSnapshot(
            id = wire.id,
            queue = wire.queue.map {
                Track(
                    id = it.id,
                    title = it.title,
                    artist = it.artist,
                    albumImageUrl = it.albumImageUrl,
                    previewUrl = null,
                    durationText = it.durationText.orEmpty(),
                    artistId = it.artistId,
                )
            },
            index = wire.index,
            playing = wire.playing,
            position = wire.position,
            members = wire.members,
            rev = wire.rev,
        )
    }

    // Los límites son los del esquema del servidor.
    private fun Track.toWire() = WireTrack(
        id = id,
        title = title.take(300),
        artist = artist.take(300),
        artistId = artistId?.take(64),
        albumImageUrl = albumImageUrl?.takeIf { it.startsWith("http") && it.length <= 600 },
        durationText = durationText.orEmpty().take(16),
    )

    private data class WireTrack(
        val id: String,
        val title: String,
        val artist: String,
        val artistId: String?,
        val albumImageUrl: String?,
        val durationText: String?,
    )

    private data class WireSnapshot(
        val id: String,
        val queue: List<WireTrack>,
        val index: Int,
        val playing: Boolean,
        val position: Double,
        val members: Int,
        val rev: Long,
    )
}

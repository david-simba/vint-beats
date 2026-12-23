package com.davidsimba.vintbeats.core.data.stats

import com.davidsimba.vintbeats.core.database.dao.ListeningStatsDao
import com.davidsimba.vintbeats.core.database.entity.ListeningStatEntity
import com.davidsimba.vintbeats.core.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class ArtistStat(
    val name: String,
    val artistId: String?,
    val thumbnailUrl: String?,
    val plays: Int,
    val listenedMs: Long,
)

data class TrackStat(
    val trackId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val plays: Int,
)

data class ListeningTotals(val plays: Int, val listenedMs: Long, val artists: Int, val tracks: Int) {
    val isEmpty: Boolean get() = plays == 0 && listenedMs == 0L
}

/** Estadísticas de escucha, solo en este teléfono. Quien las llama decide si están activadas. */
@Singleton
class ListeningStatsRepository @Inject constructor(private val dao: ListeningStatsDao) {

    /** Suma [ms] de escucha a [track]; [countsAsPlay] añade además una reproducción. */
    suspend fun record(track: Track, ms: Long, countsAsPlay: Boolean) {
        val now = System.currentTimeMillis()
        dao.insertIfAbsent(
            ListeningStatEntity(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                artistId = track.artistId,
                thumbnailUrl = track.albumImageUrl,
                plays = 0,
                listenedMs = 0L,
                lastPlayedAt = now,
            )
        )
        dao.add(
            trackId = track.id,
            title = track.title,
            artist = track.artist,
            artistId = track.artistId,
            thumbnailUrl = track.albumImageUrl,
            plays = if (countsAsPlay) 1 else 0,
            ms = ms,
            now = now,
        )
    }

    fun topArtists(limit: Int = 10): Flow<List<ArtistStat>> =
        dao.topArtists(limit).map { rows ->
            rows.map { ArtistStat(it.name, it.artistId, it.thumbnailUrl, it.plays, it.listenedMs) }
        }

    fun topTracks(limit: Int = 10): Flow<List<TrackStat>> =
        dao.topTracks(limit).map { rows ->
            rows.map { TrackStat(it.trackId, it.title, it.artist, it.thumbnailUrl, it.plays) }
        }

    fun totals(): Flow<ListeningTotals> =
        dao.totals().map { ListeningTotals(it.plays, it.listenedMs, it.artists, it.tracks) }

    suspend fun clear() = dao.clear()
}

package com.davidsimba.vintbeats.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.davidsimba.vintbeats.core.database.entity.ListeningStatEntity
import kotlinx.coroutines.flow.Flow

data class ArtistStatRow(
    val name: String,
    val artistId: String?,
    val thumbnailUrl: String?,
    val plays: Int,
    val listenedMs: Long,
)

data class StatTotalsRow(
    val plays: Int,
    val listenedMs: Long,
    val artists: Int,
    val tracks: Int,
)

@Dao
interface ListeningStatsDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(entity: ListeningStatEntity)

    @Query(
        "UPDATE listening_stats SET plays = plays + :plays, listenedMs = listenedMs + :ms, lastPlayedAt = :now, " +
            "title = :title, artist = :artist, artistId = :artistId, thumbnailUrl = :thumbnailUrl WHERE trackId = :trackId"
    )
    suspend fun add(
        trackId: String,
        title: String,
        artist: String,
        artistId: String?,
        thumbnailUrl: String?,
        plays: Int,
        ms: Long,
        now: Long,
    )

    // Con un solo MAX() SQLite toma artistId y la portada de la fila más reciente de cada artista.
    @Query(
        "SELECT artist AS name, artistId AS artistId, thumbnailUrl AS thumbnailUrl, SUM(plays) AS plays, " +
            "SUM(listenedMs) AS listenedMs, MAX(lastPlayedAt) FROM listening_stats " +
            "GROUP BY artist HAVING SUM(plays) > 0 ORDER BY plays DESC, listenedMs DESC LIMIT :limit"
    )
    fun topArtists(limit: Int): Flow<List<ArtistStatRow>>

    @Query("SELECT * FROM listening_stats WHERE plays > 0 ORDER BY plays DESC, listenedMs DESC LIMIT :limit")
    fun topTracks(limit: Int): Flow<List<ListeningStatEntity>>

    @Query(
        "SELECT COALESCE(SUM(plays), 0) AS plays, COALESCE(SUM(listenedMs), 0) AS listenedMs, " +
            "COUNT(DISTINCT CASE WHEN plays > 0 THEN artist END) AS artists, " +
            "COUNT(CASE WHEN plays > 0 THEN 1 END) AS tracks FROM listening_stats"
    )
    fun totals(): Flow<StatTotalsRow>

    @Query("DELETE FROM listening_stats")
    suspend fun clear()
}

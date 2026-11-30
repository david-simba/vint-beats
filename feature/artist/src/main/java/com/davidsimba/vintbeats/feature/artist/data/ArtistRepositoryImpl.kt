package com.davidsimba.vintbeats.feature.artist.data

import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.network.YouTubeArtistService
import javax.inject.Inject
import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.core.model.ArtistDetail
import com.davidsimba.vintbeats.core.model.ArtistDiscography
import com.davidsimba.vintbeats.core.model.ArtistMix
import com.davidsimba.vintbeats.core.model.ArtistRadio

class ArtistRepositoryImpl @Inject constructor(
    private val artistService: YouTubeArtistService
) : ArtistRepository {
    override suspend fun getArtistDetail(browseId: String): ArtistDetail =
        artistService.getArtistDetail(browseId, lite = true) ?: throw Exception("Could not load artist")

    override suspend fun getArtistSingles(browseId: String): List<Album> =
        artistService.getArtistSingles(browseId)

    override suspend fun getArtistDiscography(browseId: String): ArtistDiscography =
        artistService.getArtistDiscography(browseId) ?: throw Exception("Could not load discography")

    override suspend fun getArtistMix(artistId: String, artistName: String): ArtistMix? =
        artistService.getArtistMix(artistId, artistName)

    override suspend fun getArtistRadio(artistId: String): ArtistRadio? =
        artistService.getArtistRadio(artistId)

    override suspend fun getArtistSongs(songsBrowseId: String): List<Track> =
        artistService.getArtistSongs(songsBrowseId)
}

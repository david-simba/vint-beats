package com.davidsimba.vintbeats.core.network

import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.core.model.Artist
import com.davidsimba.vintbeats.core.model.ArtistDiscography
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.model.ArtistDetail
import com.davidsimba.vintbeats.core.model.ArtistMix
import com.davidsimba.vintbeats.core.model.ArtistRadio
import javax.inject.Inject

class YouTubeArtistService @Inject constructor(
    private val backendService: BackendService
) {
    suspend fun searchArtists(query: String): List<Artist> = backendService.searchArtists(query)
    suspend fun getArtistDetail(browseId: String, lite: Boolean = false): ArtistDetail? =
        backendService.getArtistDetail(browseId, lite)
    suspend fun getArtistSingles(browseId: String): List<Album> = backendService.getArtistSingles(browseId)
    suspend fun getArtistDiscography(browseId: String): ArtistDiscography? =
        backendService.getArtistDiscography(browseId)
    suspend fun getArtistMix(artistId: String, artistName: String): ArtistMix? =
        backendService.getArtistMix(artistId, artistName)
    suspend fun getArtistRadio(artistId: String): ArtistRadio? =
        backendService.getArtistRadio(artistId)?.let { (images, tracks) -> ArtistRadio(images, tracks) }
    suspend fun getArtistSongs(songsBrowseId: String): List<Track> = backendService.getArtistSongs(songsBrowseId)
}

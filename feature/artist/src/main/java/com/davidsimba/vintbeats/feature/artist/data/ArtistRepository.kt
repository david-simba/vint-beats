package com.davidsimba.vintbeats.feature.artist.data

import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.core.model.ArtistDetail
import com.davidsimba.vintbeats.core.model.ArtistDiscography
import com.davidsimba.vintbeats.core.model.ArtistMix
import com.davidsimba.vintbeats.core.model.ArtistRadio

interface ArtistRepository {
    suspend fun getArtistDetail(browseId: String): ArtistDetail /* sin mix ni radio */
    suspend fun getArtistSingles(browseId: String): List<Album>
    suspend fun getArtistDiscography(browseId: String): ArtistDiscography
    suspend fun getArtistMix(artistId: String, artistName: String): ArtistMix?
    suspend fun getArtistRadio(artistId: String): ArtistRadio?
    suspend fun getArtistSongs(songsBrowseId: String): List<Track>
}

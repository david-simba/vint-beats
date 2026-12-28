package com.davidsimba.vintbeats.core.model

data class ArtistDiscography(
    val albums: List<Album>,
    val singles: List<Album>,
    val eps: List<Album>,
)

package com.davidsimba.vintbeats.core.model

/** Catálogo completo de un artista, agrupado por tipo y del más nuevo al más antiguo. */
data class ArtistDiscography(
    val albums: List<Album>,
    val singles: List<Album>,
    val eps: List<Album>,
)

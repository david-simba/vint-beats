package com.davidsimba.vintbeats.core.model

data class DjItem(val track: Track)

data class DjSession(
    val intro: String,
    val items: List<DjItem>,
    val outro: String = "",
    val fallback: Boolean = false,
)

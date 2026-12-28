package com.davidsimba.vintbeats.core.model

data class Album(
    val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val year: String?,
    val type: String? = null,
)

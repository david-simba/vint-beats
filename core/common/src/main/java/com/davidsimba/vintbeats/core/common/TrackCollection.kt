package com.davidsimba.vintbeats.core.common

import com.davidsimba.vintbeats.core.model.Track
import java.util.concurrent.ConcurrentHashMap

enum class CollectionIcon { Music, ForYou }

data class TrackCollection(
    val id: String,
    val title: String,
    val subtitle: String?,
    val imageUrl: String?,
    val imageUrls: List<String> = emptyList(),
    val tracks: List<Track>,
    val icon: CollectionIcon = CollectionIcon.Music,
)

object CollectionStash {
    private val items = ConcurrentHashMap<String, TrackCollection>()

    fun put(collection: TrackCollection): String {
        items[collection.id] = collection
        return collection.id
    }

    fun get(id: String): TrackCollection? = items[id]
}

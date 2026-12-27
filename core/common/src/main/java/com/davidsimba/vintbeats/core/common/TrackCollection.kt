package com.davidsimba.vintbeats.core.common

import com.davidsimba.vintbeats.core.model.Track
import java.util.concurrent.ConcurrentHashMap

/** Una lista de canciones ya cargada (la radio de un artista, "Lo mejor de…") que se muestra en su propia pantalla. */
data class TrackCollection(
    val id: String,
    val title: String,
    val subtitle: String?,
    val imageUrl: String?,
    val imageUrls: List<String> = emptyList(),
    val tracks: List<Track>,
)

/**
 * Guarda las colecciones en memoria para pasarlas a [Screen.Collection] sin meterlas en la ruta.
 * Si el proceso muere la pantalla ya no encuentra la colección y simplemente se cierra.
 */
object CollectionStash {
    private val items = ConcurrentHashMap<String, TrackCollection>()

    fun put(collection: TrackCollection): String {
        items[collection.id] = collection
        return collection.id
    }

    fun get(id: String): TrackCollection? = items[id]
}

package com.davidsimba.vintbeats.core.common

import com.davidsimba.vintbeats.core.model.Track
import java.util.concurrent.ConcurrentHashMap

/** Icono que se dibuja en la portada cuando la colección no tiene imagen. */
enum class CollectionIcon { Music, ForYou }

/** Una lista de canciones ya cargada (la radio de un artista, "Lo mejor de…") que se muestra en su propia pantalla. */
data class TrackCollection(
    val id: String,
    val title: String,
    val subtitle: String?,
    val imageUrl: String?,
    val imageUrls: List<String> = emptyList(),
    val tracks: List<Track>,
    val icon: CollectionIcon = CollectionIcon.Music,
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

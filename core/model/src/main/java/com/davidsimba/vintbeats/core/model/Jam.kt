package com.davidsimba.vintbeats.core.model

/** Estado de una sala de escucha compartida, tal como lo envía el servidor. */
data class JamSnapshot(
    val id: String,
    val queue: List<Track>,
    val index: Int,
    val playing: Boolean,
    /** Segundos; ya adelantados al momento del envío. */
    val position: Double,
    val members: Int,
    /** Crece con cada cambio: permite descartar estados atrasados. */
    val rev: Long,
)

/** Lo que un oyente le puede pedir a la sala. Las posiciones van en segundos. */
sealed interface JamCommand {
    data class Add(val track: Track, val next: Boolean) : JamCommand
    /** [from] evita que dos oyentes salten la misma canción dos veces. */
    data class Jump(val index: Int, val from: Int? = null) : JamCommand
    data class Pause(val position: Double) : JamCommand
    data class Resume(val position: Double) : JamCommand
    data class Seek(val position: Double) : JamCommand
    data class Remove(val index: Int) : JamCommand
}

/** La sala ya no existe en el servidor. */
class JamNotFoundException : Exception("Jam not found")

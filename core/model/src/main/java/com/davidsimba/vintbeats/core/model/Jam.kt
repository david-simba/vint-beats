package com.davidsimba.vintbeats.core.model

data class JamSnapshot(
    val id: String,
    val queue: List<Track>,
    val index: Int,
    val playing: Boolean,
    val position: Double,
    val members: Int,
    val rev: Long,
)

sealed interface JamCommand {
    data class Add(val track: Track, val next: Boolean) : JamCommand
    data class Jump(val index: Int, val from: Int? = null) : JamCommand
    data class Pause(val position: Double) : JamCommand
    data class Resume(val position: Double) : JamCommand
    data class Seek(val position: Double) : JamCommand
    data class Remove(val index: Int) : JamCommand
}

class JamNotFoundException : Exception("Jam not found")

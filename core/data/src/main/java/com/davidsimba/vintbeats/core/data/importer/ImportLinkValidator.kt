package com.davidsimba.vintbeats.core.data.importer

import java.net.URI

/** Comprueba que un enlace sea de una playlist del servicio elegido. */
object ImportLinkValidator {
    private val spotifyPath = Regex("^(/intl-[a-zA-Z-]+)?/playlist/[A-Za-z0-9]+/?$")
    private val youtubeHosts = setOf("music.youtube.com", "www.youtube.com", "youtube.com", "m.youtube.com")

    fun isValid(source: ImportSource, link: String): Boolean {
        val text = link.trim()
        if (text.isEmpty()) return false
        if (source == ImportSource.Spotify && text.startsWith("spotify:playlist:")) {
            return text.removePrefix("spotify:playlist:").isNotBlank()
        }
        val uri = runCatching {
            URI(if (text.contains("://")) text else "https://$text")
        }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path.orEmpty()
        return when (source) {
            ImportSource.Spotify -> host == "open.spotify.com" && spotifyPath.matches(path)
            ImportSource.YouTubeMusic -> host in youtubeHosts && path == "/playlist" && hasListParam(uri.rawQuery)
        }
    }

    private fun hasListParam(query: String?): Boolean =
        query.orEmpty().split("&").any { it.startsWith("list=") && it.length > "list=".length }
}

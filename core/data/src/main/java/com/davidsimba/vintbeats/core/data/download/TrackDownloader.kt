package com.davidsimba.vintbeats.core.data.download

import android.content.Context
import android.util.Log
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.data.library.TrackRepository
import com.davidsimba.vintbeats.core.data.stream.YouTubeStreamService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import com.davidsimba.vintbeats.core.common.SnackbarController
import com.davidsimba.vintbeats.core.common.SnackbarEvent

@Singleton
class TrackDownloader @Inject constructor(
    private val repository: TrackRepository,
    private val streamService: YouTubeStreamService,
    private val progressStore: DownloadProgressStore,
    @ApplicationContext private val context: Context,
) {
    suspend fun download(track: Track, streamUrl: String? = null, resume: Boolean = false, silent: Boolean = false): Boolean {
        val saved = repository.getTrackByVideoId(track.id)
        if (!resume && saved?.isDownloading == true) return true
        if (saved?.audioFilePath?.let { File(it).length() > 0 } == true) return true
        try {
            repository.startDownload(track)
            if (!silent) SnackbarController.emit(SnackbarEvent.DownloadStarted)
            val url = streamUrl ?: streamService.getAudioStreamUrl(track.id)
            val audioFilePath = streamService.downloadAudio(
                videoId = track.id,
                streamUrl = url,
                destDir = context.filesDir,
                onProgress = { progressStore.set(track.id, it) }
            )
            progressStore.remove(track.id)
            repository.finishDownload(track.id, audioFilePath)
            if (audioFilePath == null && !silent) SnackbarController.emit(SnackbarEvent.DownloadError)
            return audioFilePath != null
        } catch (e: Exception) {
            Log.e("TrackDownloader", "[${track.id}] download failed: ${e::class.simpleName}: ${e.message}", e)
            progressStore.remove(track.id)
            repository.finishDownload(track.id, null)
            if (!silent) SnackbarController.emit(SnackbarEvent.DownloadError)
            return false
        }
    }
}

package com.davidsimba.vintbeats.core.data.download

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.Flow
import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.davidsimba.vintbeats.core.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Encola la descarga de una canción con WorkManager: sigue aunque se salga de la pantalla o se cierre la app. */
@Singleton
class DownloadScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /** Pone una canción al final de la cola de descargas. */
    fun enqueue(track: Track) = enqueueAll(listOf(track), silent = false)

    /**
     * Pone varias canciones al final de la cola (un álbum o una playlist). Se bajan de una en una, en orden:
     * una cadena de trabajos única, así solo hay una descarga activa, una notificación y el reproductor no compite.
     * Si una canción ya está en el teléfono, su turno termina al instante.
     */
    fun enqueueAll(tracks: List<Track>, silent: Boolean = tracks.size > 1) {
        if (tracks.isEmpty()) return
        val requests = tracks.mapIndexed { index, track -> request(track, silent, index + 1, tracks.size) }
        var chain = WorkManager.getInstance(context)
            .beginUniqueWork(QUEUE_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, requests.first())
        requests.drop(1).forEach { chain = chain.then(it) }
        chain.enqueue()
    }

    private fun request(track: Track, silent: Boolean, position: Int, total: Int) =
        OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(
                workDataOf(
                    DownloadWorker.KEY_ID to track.id,
                    DownloadWorker.KEY_TITLE to track.title,
                    DownloadWorker.KEY_ARTIST to track.artist,
                    DownloadWorker.KEY_IMAGE to track.albumImageUrl,
                    DownloadWorker.KEY_DURATION to track.durationText,
                    DownloadWorker.KEY_ARTIST_ID to track.artistId,
                    DownloadWorker.KEY_SILENT to silent,
                    DownloadWorker.KEY_POSITION to position,
                    DownloadWorker.KEY_TOTAL to total,
                ),
            )
            .addTag(TAG)
            .addTag(TRACK_TAG_PREFIX + track.id)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()

    /** Canciones con una descarga en cola o en curso (aún sin conexión, o ya bajando). */
    val activeTrackIds: Flow<Set<String>> = WorkManager.getInstance(context)
        .getWorkInfosByTagFlow(TAG)
        .map { infos ->
            infos.filter { !it.state.isFinished }
                .flatMap { info -> info.tags.filter { it.startsWith(TRACK_TAG_PREFIX) }.map { it.removePrefix(TRACK_TAG_PREFIX) } }
                .toSet()
        }
        .distinctUntilChanged()

    private companion object {
        const val QUEUE_NAME = "download_queue"
        const val TAG = "vint_download"
        const val TRACK_TAG_PREFIX = "track:"
    }
}

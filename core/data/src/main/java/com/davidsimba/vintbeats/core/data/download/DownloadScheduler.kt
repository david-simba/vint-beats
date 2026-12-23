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
    /** Una sola descarga por canción: si ya está en cola o en curso, no hace nada. */
    fun enqueue(track: Track) {
        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(
                workDataOf(
                    DownloadWorker.KEY_ID to track.id,
                    DownloadWorker.KEY_TITLE to track.title,
                    DownloadWorker.KEY_ARTIST to track.artist,
                    DownloadWorker.KEY_IMAGE to track.albumImageUrl,
                    DownloadWorker.KEY_DURATION to track.durationText,
                    DownloadWorker.KEY_ARTIST_ID to track.artistId,
                ),
            )
            .addTag(TAG)
            .addTag(TRACK_TAG_PREFIX + track.id)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("download_${track.id}", ExistingWorkPolicy.KEEP, request)
    }

    /** Encola varias canciones de una vez (un álbum o una playlist). Las que ya estaban en cola se respetan. */
    fun enqueueAll(tracks: List<Track>) = tracks.forEach(::enqueue)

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
        const val TAG = "vint_download"
        const val TRACK_TAG_PREFIX = "track:"
    }
}

package com.davidsimba.vintbeats.core.data.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.davidsimba.vintbeats.core.data.R
import com.davidsimba.vintbeats.core.model.Track
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Descarga una canción en segundo plano con una notificación de progreso. */
@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters,
    private val downloader: TrackDownloader,
    private val progressStore: DownloadProgressStore,
) : CoroutineWorker(appContext, params) {

    private val track = Track(
        id = inputData.getString(KEY_ID).orEmpty(),
        title = inputData.getString(KEY_TITLE).orEmpty(),
        artist = inputData.getString(KEY_ARTIST).orEmpty(),
        albumImageUrl = inputData.getString(KEY_IMAGE),
        previewUrl = null,
        durationText = inputData.getString(KEY_DURATION).orEmpty(),
        artistId = inputData.getString(KEY_ARTIST_ID),
    )
    /** Mismo número para todas: la notificación se actualiza en su sitio en vez de aparecer una por canción. */
    private val notificationId = DOWNLOAD_NOTIFICATION_ID
    private val silent = inputData.getBoolean(KEY_SILENT, false)
    private val position = inputData.getInt(KEY_POSITION, 1)
    private val total = inputData.getInt(KEY_TOTAL, 1)

    override suspend fun getForegroundInfo(): ForegroundInfo = foregroundInfo(progress = null)

    override suspend fun doWork(): Result {
        if (track.id.isEmpty()) return Result.failure()
        setForeground(foregroundInfo(progress = null))
        val succeeded = coroutineScope {
            val manager = appContext.getSystemService(NotificationManager::class.java)
            val updates = launch {
                // Cada 5 %: actualizar la notificación en cada punto sobrecarga el sistema.
                progressStore.progress.map { it[track.id]?.let { v -> (v * 20).toInt() } }.distinctUntilChanged().collect { step ->
                    manager.notify(notificationId, buildNotification(step?.let { it / 20f }))
                }
            }
            try {
                // Sin streamUrl: se pide uno nuevo en cada intento, porque el anterior pudo caducar.
                downloader.download(track, resume = true, silent = silent)
            } finally {
                updates.cancel()
            }
        }
        // Un fallo se avisa y queda en la lista, pero no corta la cola: las demás canciones siguen.
        if (!succeeded) notifyFailure()
        return Result.success()
    }

    /** Avisa de que la descarga falló; al tocar el aviso se abre la página de descargas. */
    private fun notifyFailure() {
        val manager = appContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(ERROR_CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(ERROR_CHANNEL_ID, appContext.getString(R.string.download_error_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val notification = NotificationCompat.Builder(appContext, ERROR_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(appContext.getString(R.string.download_failed_title))
            .setContentText(appContext.getString(R.string.download_failed_text, track.title, track.artist))
            .setContentIntent(openDownloadsIntent())
            .setAutoCancel(true)
            .build()
        manager.notify(notificationId + 1, notification)
    }

    /** Abre la app y lleva a la página de descargas. */
    private fun openDownloadsIntent(): PendingIntent? {
        val launch = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
            ?.putExtra(EXTRA_OPEN_DOWNLOADS, true) ?: return null
        return PendingIntent.getActivity(appContext, 0, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun foregroundInfo(progress: Float?): ForegroundInfo {
        val notification = buildNotification(progress)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(notificationId, notification)
        }
    }

    private fun notificationText(): String {
        val base = appContext.getString(R.string.download_notification_text, track.artist)
        return if (total > 1) appContext.getString(R.string.download_notification_position, position, total) + " · " + base else base
    }

    private fun buildNotification(progress: Float?): Notification {
        val manager = appContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, appContext.getString(R.string.download_channel_name), NotificationManager.IMPORTANCE_LOW),
            )
        }
        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(track.title)
            .setContentText(notificationText())
            .setContentIntent(openDownloadsIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        if (progress == null) builder.setProgress(0, 0, true) else builder.setProgress(100, (progress * 100).toInt(), false)
        return builder.build()
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_ARTIST = "artist"
        const val KEY_IMAGE = "image"
        const val KEY_DURATION = "duration"
        const val KEY_ARTIST_ID = "artist_id"
        const val KEY_SILENT = "silent"
        const val KEY_POSITION = "position"
        const val KEY_TOTAL = "total"
        /** Extra del intent que pide a la app abrir la página de descargas. */
        const val EXTRA_OPEN_DOWNLOADS = "open_downloads"
        private const val DOWNLOAD_NOTIFICATION_ID = 7001
        private const val CHANNEL_ID = "downloads"
        private const val ERROR_CHANNEL_ID = "download_errors"
    }
}

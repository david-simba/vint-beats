package com.davidsimba.vintbeats.core.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class SnackbarEvent {
    object DownloadStarted : SnackbarEvent()
    object DownloadSuccess : SnackbarEvent()
    object DownloadError : SnackbarEvent()
    object WentOffline : SnackbarEvent()
    object BackOnline : SnackbarEvent()
    object TrackUnavailableOffline : SnackbarEvent()
    object JamAdded : SnackbarEvent()
    object JamAlreadyPlaying : SnackbarEvent()
    object JamNotAllowed : SnackbarEvent()
    object JamFailed : SnackbarEvent()
    object JamEnded : SnackbarEvent()
}

object SnackbarController {
    private val _events = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SnackbarEvent> = _events.asSharedFlow()

    fun emit(event: SnackbarEvent) {
        _events.tryEmit(event)
    }
}

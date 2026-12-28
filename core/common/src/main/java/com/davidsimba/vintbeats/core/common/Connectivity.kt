package com.davidsimba.vintbeats.core.common

import kotlinx.coroutines.flow.StateFlow

interface Connectivity {
    val isOnline: StateFlow<Boolean>
}

interface CachedAudioIndex {
    fun isCached(trackId: String): Boolean
}

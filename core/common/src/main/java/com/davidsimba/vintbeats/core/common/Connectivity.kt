package com.davidsimba.vintbeats.core.common

import kotlinx.coroutines.flow.StateFlow

/** Estado de la conexión a internet. Lo implementa :app con `ConnectivityManager`. */
interface Connectivity {
    val isOnline: StateFlow<Boolean>
}

/** Qué canciones están completas en la caché de audio y se pueden reproducir sin internet. */
interface CachedAudioIndex {
    fun isCached(trackId: String): Boolean
}

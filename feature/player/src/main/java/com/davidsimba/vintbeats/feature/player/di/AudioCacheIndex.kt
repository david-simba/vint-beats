package com.davidsimba.vintbeats.feature.player.di

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.SimpleCache
import com.davidsimba.vintbeats.core.common.CachedAudioIndex
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

/**
 * La caché de audio guarda cada canción bajo su id (ver `MediaItem.setCustomCacheKey` en el player),
 * porque la URL del stream cambia en cada reproducción. Una canción cuenta como disponible sin internet
 * solo si todos sus bytes están en la caché.
 */
@OptIn(UnstableApi::class)
@Singleton
class AudioCacheIndex @Inject constructor(
    private val cache: SimpleCache,
) : CachedAudioIndex {
    override fun isCached(trackId: String): Boolean {
        val length = ContentMetadata.getContentLength(cache.getContentMetadata(trackId))
        if (length <= 0L || length == C.LENGTH_UNSET.toLong()) return false
        return cache.isCached(trackId, 0, length)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioCacheIndexModule {
    @Binds abstract fun cachedAudioIndex(impl: AudioCacheIndex): CachedAudioIndex
}

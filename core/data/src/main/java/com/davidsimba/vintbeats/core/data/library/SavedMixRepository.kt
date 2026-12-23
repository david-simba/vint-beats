package com.davidsimba.vintbeats.core.data.library

import com.davidsimba.vintbeats.core.database.dao.SavedMixDao
import com.davidsimba.vintbeats.core.database.entity.SavedMixEntity
import com.davidsimba.vintbeats.core.model.SavedMix
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedMixRepository @Inject constructor(private val dao: SavedMixDao) {

    fun getSavedMixes(): Flow<List<SavedMix>> = dao.getAll().map { list ->
        list.map { SavedMix(it.playlistId, it.title, it.thumbnailUrl, it.artistId, it.artistName, it.savedAt) }
    }

    fun isSaved(playlistId: String): Flow<Boolean> = dao.isSaved(playlistId)

    suspend fun save(playlistId: String, title: String, thumbnailUrl: String?, artistId: String?, artistName: String?) =
        dao.insert(SavedMixEntity(playlistId, title, thumbnailUrl, artistId, artistName))

    suspend fun unsave(playlistId: String) = dao.delete(playlistId)
}

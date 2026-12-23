package com.davidsimba.vintbeats.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.davidsimba.vintbeats.core.database.entity.SavedMixEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMixDao {
    @Query("SELECT * FROM saved_mixes ORDER BY savedAt DESC")
    fun getAll(): Flow<List<SavedMixEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_mixes WHERE playlistId = :playlistId)")
    fun isSaved(playlistId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mix: SavedMixEntity)

    @Query("DELETE FROM saved_mixes WHERE playlistId = :playlistId")
    suspend fun delete(playlistId: String)
}

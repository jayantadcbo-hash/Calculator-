package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    @Query("SELECT * FROM vault_media WHERE mediaType = 'PHOTO' ORDER BY dateVaulted DESC")
    fun getAllPhotos(): Flow<List<VaultMediaItem>>

    @Query("SELECT * FROM vault_media WHERE mediaType = 'VIDEO' ORDER BY dateVaulted DESC")
    fun getAllVideos(): Flow<List<VaultMediaItem>>

    @Query("SELECT * FROM vault_media WHERE id = :id LIMIT 1")
    fun getMediaById(id: Int): Flow<VaultMediaItem?>

    @Query("SELECT SUM(fileSize) FROM vault_media")
    fun getTotalVaultSizeBytes(): Flow<Long?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(item: VaultMediaItem): Long

    @Delete
    suspend fun deleteMedia(item: VaultMediaItem)

    @Query("DELETE FROM vault_media WHERE id = :id")
    suspend fun deleteMediaById(id: Int)
}

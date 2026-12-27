package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_media")
data class VaultMediaItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fileName: String,
    val filePath: String,
    val originalUri: String? = null,
    val mediaType: String, // "PHOTO" or "VIDEO"
    val mimeType: String,
    val fileSize: Long,
    val dateVaulted: Long = System.currentTimeMillis(),
    val durationMs: Long? = null
)

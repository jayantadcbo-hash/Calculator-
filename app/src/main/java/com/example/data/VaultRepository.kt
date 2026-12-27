package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

class VaultRepository(
    private val context: Context,
    private val vaultDao: VaultDao
) {
    val allPhotos: Flow<List<VaultMediaItem>> = vaultDao.getAllPhotos()
    val allVideos: Flow<List<VaultMediaItem>> = vaultDao.getAllVideos()
    val totalStorageBytes: Flow<Long?> = vaultDao.getTotalVaultSizeBytes()

    fun getMediaById(id: Int): Flow<VaultMediaItem?> = vaultDao.getMediaById(id)

    suspend fun importMedia(uri: Uri, isVideo: Boolean): Result<VaultMediaItem> = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            // 1. Resolve file name and mime type
            var displayName = if (isVideo) "video_${System.currentTimeMillis()}.mp4" else "photo_${System.currentTimeMillis()}.jpg"
            var mimeType = if (isVideo) "video/mp4" else "image/jpeg"
            var size = 0L

            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        val name = cursor.getString(nameIndex)
                        if (!name.isNullOrBlank()) displayName = name
                    }
                    if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
                }
            }

            val typeFromResolver = contentResolver.getType(uri)
            if (!typeFromResolver.isNullOrEmpty()) {
                mimeType = typeFromResolver
            }

            // 2. Prepare internal vault directory
            val folderName = if (isVideo) "vault_videos" else "vault_photos"
            val vaultDir = File(context.filesDir, folderName).apply {
                if (!exists()) mkdirs()
            }

            // Obfuscate extension or use timestamped internal file name for security
            val internalFileName = "vlt_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.dat"
            val destFile = File(vaultDir, internalFileName)

            // 3. Copy bytes to app-private directory
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return@withContext Result.failure(Exception("Could not read media from source."))

            if (size <= 0L) {
                size = destFile.length()
            }

            val mediaTypeStr = if (isVideo) "VIDEO" else "PHOTO"

            // 4. Save metadata to Room database
            val item = VaultMediaItem(
                fileName = displayName,
                filePath = destFile.absolutePath,
                originalUri = uri.toString(),
                mediaType = mediaTypeStr,
                mimeType = mimeType,
                fileSize = size,
                dateVaulted = System.currentTimeMillis()
            )

            val newId = vaultDao.insertMedia(item)
            val insertedItem = item.copy(id = newId.toInt())

            Result.success(insertedItem)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun restoreToGallery(item: VaultMediaItem): Result<String> = withContext(Dispatchers.IO) {
        try {
            val vaultFile = File(item.filePath)
            if (!vaultFile.exists()) {
                vaultDao.deleteMedia(item)
                return@withContext Result.failure(Exception("File no longer exists in vault."))
            }

            val isVideo = item.mediaType == "VIDEO"
            val contentResolver = context.contentResolver

            val targetUri: Uri?
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, item.fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, item.mimeType)
                    val relativePath = if (isVideo) "${Environment.DIRECTORY_MOVIES}/CalculatorVault" else "${Environment.DIRECTORY_PICTURES}/CalculatorVault"
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val collection = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                val restoredUri = contentResolver.insert(collection, contentValues)
                    ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry."))

                contentResolver.openOutputStream(restoredUri)?.use { outputStream ->
                    FileInputStream(vaultFile).use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                contentResolver.update(restoredUri, contentValues, null, null)
                targetUri = restoredUri
            } else {
                // Pre-Android 10 legacy fallback
                val publicDir = Environment.getExternalStoragePublicDirectory(
                    if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                )
                val vaultOutDir = File(publicDir, "CalculatorVault").apply { if (!exists()) mkdirs() }
                val restoredFile = File(vaultOutDir, item.fileName)

                FileInputStream(vaultFile).use { inputStream ->
                    FileOutputStream(restoredFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                targetUri = Uri.fromFile(restoredFile)
            }

            // Successfully restored! Now remove from vault storage and DB
            vaultFile.delete()
            vaultDao.deleteMedia(item)

            Result.success("Restored ${item.fileName} back to device Gallery.")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun deletePermanently(item: VaultMediaItem): Boolean = withContext(Dispatchers.IO) {
        try {
            val vaultFile = File(item.filePath)
            if (vaultFile.exists()) {
                vaultFile.delete()
            }
            vaultDao.deleteMedia(item)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

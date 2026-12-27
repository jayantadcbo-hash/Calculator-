package com.example.ui.vault

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.VaultDatabase
import com.example.data.VaultMediaItem
import com.example.data.VaultPreferencesRepository
import com.example.data.VaultRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val db = VaultDatabase.getDatabase(application)
    private val repository = VaultRepository(application, db.vaultDao())
    private val prefsRepository = VaultPreferencesRepository(application)

    val photosList: StateFlow<List<VaultMediaItem>> = repository.allPhotos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val videosList: StateFlow<List<VaultMediaItem>> = repository.allVideos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalStorageBytes: StateFlow<Long?> = repository.totalStorageBytes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    fun importMediaUris(uris: List<Uri>, isVideo: Boolean) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isImporting.value = true
            var successCount = 0
            var failCount = 0

            for (uri in uris) {
                val result = repository.importMedia(uri, isVideo)
                if (result.isSuccess) {
                    successCount++
                } else {
                    failCount++
                }
            }

            _isImporting.value = false
            val typeStr = if (isVideo) "video(s)" else "photo(s)"
            if (failCount == 0) {
                _userMessage.emit("Successfully imported $successCount $typeStr to Vault!")
            } else {
                _userMessage.emit("Imported $successCount $typeStr. Failed to import $failCount file(s).")
            }
        }
    }

    fun restoreMedia(item: VaultMediaItem) {
        viewModelScope.launch {
            val result = repository.restoreToGallery(item)
            if (result.isSuccess) {
                _userMessage.emit(result.getOrDefault("Restored file to public Gallery."))
            } else {
                _userMessage.emit("Failed to restore: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun deleteMedia(item: VaultMediaItem) {
        viewModelScope.launch {
            val success = repository.deletePermanently(item)
            if (success) {
                _userMessage.emit("Permanently deleted from Vault.")
            } else {
                _userMessage.emit("Error deleting file.")
            }
        }
    }

    fun getCurrentPin(): String = prefsRepository.getPin()

    fun updatePin(newPin: String): Boolean {
        if (newPin.length < 4) return false
        prefsRepository.setPin(newPin)
        viewModelScope.launch {
            _userMessage.emit("Vault PIN updated to: $newPin")
        }
        return true
    }

    fun setSecurityQuestion(question: String, answer: String) {
        prefsRepository.setSecurityQuestion(question, answer)
        viewModelScope.launch {
            _userMessage.emit("Security question updated.")
        }
    }

    fun getSecurityQuestion(): String = prefsRepository.getSecurityQuestion()
}

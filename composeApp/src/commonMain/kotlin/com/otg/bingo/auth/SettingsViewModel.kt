package com.otg.bingo.auth

import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.MediaRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(
    val authRepository: AuthRepository,
    val mediaRepository: MediaRepository,
) {
    private val _events = MutableSharedFlow<SettingsUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SettingsUiEvent> = _events.asSharedFlow()

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    suspend fun signOut() {
        _uploadState.value = UploadState.Idle
        authRepository.signOut()
        _events.tryEmit(SettingsUiEvent.SignOutSuccessMessage("Successfully signed out"))
    }

    suspend fun uploadProfilePicture(bytes: ByteArray) {
        _uploadState.value = UploadState.Loading
        val uploadResult =
            mediaRepository.uploadMedia(
                bytes = bytes,
                mimeType = "image/jpeg",
                pathPrefix = "avatars",
            )
        uploadResult.fold(
            onSuccess = { mediaRecord ->
                val updateResult = mediaRepository.updateProfileMedia(mediaRecord.id)
                updateResult.fold(
                    onSuccess = {
                        authRepository.updateAvatarUrl(mediaRecord.publicUrl)
                        _uploadState.value = UploadState.Success(mediaRecord.publicUrl)
                    },
                    onFailure = {
                        _uploadState.value = UploadState.Idle
                        _events.tryEmit(SettingsUiEvent.ShowErrorMessage("Failed to update profile, please try again"))
                    },
                )
            },
            onFailure = {
                _uploadState.value = UploadState.Idle
                _events.tryEmit(SettingsUiEvent.ShowErrorMessage("Upload failed, please try again"))
            },
        )
    }

    sealed interface UploadState {
        data object Idle : UploadState

        data object Loading : UploadState

        data class Success(
            val avatarUrl: String,
        ) : UploadState
    }

    sealed interface SettingsUiEvent {
        data class SignOutSuccessMessage(
            val message: String,
        ) : SettingsUiEvent

        data class ShowErrorMessage(
            val message: String,
        ) : SettingsUiEvent
    }
}

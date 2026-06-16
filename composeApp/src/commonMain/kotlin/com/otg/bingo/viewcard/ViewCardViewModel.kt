package com.otg.bingo.viewcard

import com.otg.bingo.model.AppConfig
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.model.CardTile
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.BingoRepository
import com.otg.bingo.repository.MediaRepository
import com.otg.bingo.repository.RemoteConfigRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ViewCardViewModel(
    val repository: BingoRepository,
    val mediaRepository: MediaRepository,
    val authRepository: AuthRepository,
    private val remoteConfigRepository: RemoteConfigRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _appConfig = MutableStateFlow(AppConfig())
    val appConfig: StateFlow<AppConfig> = _appConfig.asStateFlow()

    init {
        scope.launch {
            remoteConfigRepository.getConfig().collect { result ->
                result.onSuccess { _appConfig.value = it }
            }
        }
    }

    private val _tileUploadState = MutableStateFlow<Map<Int, TileUploadState>>(emptyMap())
    val tileUploadState: StateFlow<Map<Int, TileUploadState>> = _tileUploadState.asStateFlow()

    sealed interface TileUploadState {
        data object Loading : TileUploadState

        data class Done(
            val publicUrl: String,
            val isVerified: Boolean = false,
        ) : TileUploadState
    }

    suspend fun uploadTileMedia(
        cardId: Int,
        tileIndex: Int,
        bytes: ByteArray,
    ) {
        _tileUploadState.value += (tileIndex to TileUploadState.Loading)

        // Ensure a CompletedTiles row exists before we PATCH it with the media id.
        val alreadyCompleted = tileIndex in _completedIndices.value
        if (!alreadyCompleted) {
            val completeResult = repository.setTileCompleted(cardId, tileIndex, true)
            if (completeResult.isFailure) {
                _tileUploadState.value -= tileIndex
                _events.tryEmit(ViewCardUiEvent.ErrorMessage("Failed to mark tile complete"))
                return
            }
            _completedIndices.value = _completedIndices.value + tileIndex
        }

        val uploadResult =
            mediaRepository.uploadMedia(
                bytes = bytes,
                mimeType = "image/jpeg",
                pathPrefix = "tiles",
            )
        uploadResult.fold(
            onSuccess = { mediaRecord ->
                val attachResult = mediaRepository.attachMediaToTile(cardId, tileIndex, mediaRecord.id)
                if (attachResult.isSuccess) {
                    _tileUploadState.value += (tileIndex to TileUploadState.Done(mediaRecord.publicUrl))
                    // Check for bingo if this long-press was also the completing action.
                    if (!alreadyCompleted) {
                        repository
                            .getCardCompleted(cardId)
                            .onSuccess { isComplete ->
                                _isCardComplete.value = isComplete
                                if (isComplete) _events.tryEmit(ViewCardUiEvent.BingoAchieved)
                            }
                    }
                } else {
                    _tileUploadState.value -= tileIndex
                    _events.tryEmit(ViewCardUiEvent.ErrorMessage("Failed to attach photo"))
                }
            },
            onFailure = {
                _tileUploadState.value -= tileIndex
                _events.tryEmit(ViewCardUiEvent.ErrorMessage("Photo upload failed, please try again"))
            },
        )
    }

    private val _completedIndices = MutableStateFlow<Set<Int>>(emptySet())
    val completedIndices: StateFlow<Set<Int>> = _completedIndices.asStateFlow()

    private val _hasExistingIncompleteCard = MutableStateFlow(false)
    val hasExistingIncompleteCard: StateFlow<Boolean> = _hasExistingIncompleteCard.asStateFlow()

    private val _cardOwnerInfo = MutableStateFlow<CardOwnerInfo?>(null)
    val cardOwnerInfo: StateFlow<CardOwnerInfo?> = _cardOwnerInfo.asStateFlow()

    private val _isCardComplete = MutableStateFlow(false)
    val isCardComplete: StateFlow<Boolean> = _isCardComplete.asStateFlow()

    private val _isCardVerified = MutableStateFlow(false)
    val isCardVerified: StateFlow<Boolean> = _isCardVerified.asStateFlow()

    private val _gameThemeName = MutableStateFlow<String?>(null)
    val gameThemeName: StateFlow<String?> = _gameThemeName.asStateFlow()

    // TODO can we inject?
    fun isEditable(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    fun canDelete(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    suspend fun loadTiles(mode: ViewCardMode): Result<List<CardTile>> {
        _completedIndices.value = emptySet()
        _tileUploadState.value = emptyMap()
        _cardOwnerInfo.value = null
        _gameThemeName.value = null
        _isCardComplete.value = false
        _isCardVerified.value = false
        return when (mode) {
            is ViewCardMode.Create -> {
                _gameThemeName.value = mode.gameTheme.name
                repository
                    .hasIncompleteCardForTheme(mode.gameTheme.id)
                    .onSuccess { _hasExistingIncompleteCard.value = it }
                repository.getCardTilesForTheme(mode.gameTheme.id)
            }

            is ViewCardMode.ViewOwn -> {
                repository.getCard(mode.cardId).onSuccess { card ->
                    _gameThemeName.value = card.gameTheme.name
                    _isCardComplete.value = card.isComplete
                    _isCardVerified.value = card.isVerified
                    authRepository.currentUser().first()?.let { user ->
                        _cardOwnerInfo.value =
                            CardOwnerInfo(
                                username = user.displayName ?: "You",
                                avatarUrl = user.avatarUrl,
                                createdAt = card.createdAt,
                            )
                    }
                }
                val tilesResult = repository.getCardTilesForCard(mode.cardId)
                loadCompletedTilesWithMedia(mode.cardId)
                tilesResult
            }

            is ViewCardMode.ViewOther -> {
                repository.getCard(mode.cardId).onSuccess { card ->
                    _gameThemeName.value = card.gameTheme.name
                    _isCardComplete.value = card.isComplete
                    _isCardVerified.value = card.isVerified
                }
                val tilesResult = repository.getCardTilesForCard(mode.cardId)
                loadCompletedTilesWithMedia(mode.cardId)
                repository.getCardOwnerInfo(mode.cardId).onSuccess { _cardOwnerInfo.value = it }
                tilesResult
            }
        }
    }

    private suspend fun loadCompletedTilesWithMedia(cardId: Int) {
        repository.getCompletedTileIndices(cardId).onSuccess { tileDataMap ->
            _completedIndices.value = tileDataMap.keys
            _tileUploadState.value =
                tileDataMap.entries
                    .mapNotNull { (index, data) ->
                        data.mediaUrl?.let { index to TileUploadState.Done(it, data.isVerified) }
                    }.toMap()
        }
    }

    suspend fun playCard(gameThemeId: Int) {
        val result = repository.saveCard(gameThemeId)
        result.fold(
            onSuccess = { cardId ->
                _events.tryEmit(ViewCardUiEvent.CreateCardSuccessMessage("Card successfully played", cardId))
            },
            onFailure = {
                _events.tryEmit(ViewCardUiEvent.ErrorMessage("Technical issue, please try again later"))
            },
        )
    }

    suspend fun deleteCard(cardId: Int) {
        val result = repository.deleteCard(cardId)
        if (result.isSuccess) {
            _events.tryEmit(ViewCardUiEvent.CardDeleted)
        } else {
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Failed to delete card, please try again"))
        }
    }

    suspend fun markTileComplete(
        cardId: Int,
        tileIndex: Int,
        completed: Boolean,
    ) {
        val previous = _completedIndices.value
        _completedIndices.value = if (completed) previous + tileIndex else previous - tileIndex

        val result = repository.setTileCompleted(cardId, tileIndex, completed)
        if (result.isFailure) {
            _completedIndices.value = previous
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Technical issue, please try again later"))
            return
        }

        repository
            .getCardCompleted(cardId)
            .onSuccess { isComplete ->
                _isCardComplete.value = isComplete
                if (isComplete) _events.tryEmit(ViewCardUiEvent.BingoAchieved)
            }
    }

    private val _events = MutableSharedFlow<ViewCardUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ViewCardUiEvent> = _events.asSharedFlow()

    sealed interface ViewCardUiEvent {
        data class CreateCardSuccessMessage(
            val message: String,
            val cardId: Int,
        ) : ViewCardUiEvent

        data class ErrorMessage(
            val message: String,
        ) : ViewCardUiEvent

        data object BingoAchieved : ViewCardUiEvent

        data object CardDeleted : ViewCardUiEvent
    }
}

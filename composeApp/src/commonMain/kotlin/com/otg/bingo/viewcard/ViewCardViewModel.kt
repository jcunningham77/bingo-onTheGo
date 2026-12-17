package com.otg.bingo.viewcard

import androidx.compose.ui.geometry.Rect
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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

    // Window bounds of each tile on the open card, so the tile dialog can grow out of the tapped tile.
    val tileBounds = mutableMapOf<Int, Rect>()

    // While a tile dialog is open it shows errors inline, so the card's snackbar stays quiet.
    var isTileDialogOpen = false

    private val _tiles = MutableStateFlow<List<CardTile>?>(null)
    val tiles: StateFlow<List<CardTile>?> = _tiles.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()

    // Id of the card saved from the open Create card by its first action.
    private var savedCardId: Int? = null
    private val saveMutex = Mutex()

    suspend fun uploadTileMedia(
        mode: ViewCardMode,
        tileIndex: Int,
        bytes: ByteArray,
    ) {
        _tileUploadState.value += (tileIndex to TileUploadState.Loading)
        val started = startCard(mode)
        val cardId =
            started?.cardId ?: run {
                _tileUploadState.value -= tileIndex
                return
            }

        // Ensure a CompletedTiles row exists before we PATCH it with the media id.
        val alreadyCompleted = tileIndex in _completedIndices.value
        if (!alreadyCompleted) {
            val completeResult = repository.setTileCompleted(cardId, tileIndex, true)
            if (completeResult.isFailure) {
                _tileUploadState.value -= tileIndex
                undoStart(started)
                _events.tryEmit(ViewCardUiEvent.ErrorMessage("Failed to mark tile complete"))
                return
            }
            _completedIndices.value = _completedIndices.value + tileIndex
        }
        finishStart(started)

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

    private val _cardOwnerInfo = MutableStateFlow<CardOwnerInfo?>(null)
    val cardOwnerInfo: StateFlow<CardOwnerInfo?> = _cardOwnerInfo.asStateFlow()

    private val _isCardComplete = MutableStateFlow(false)
    val isCardComplete: StateFlow<Boolean> = _isCardComplete.asStateFlow()

    private val _isCardVerified = MutableStateFlow(false)
    val isCardVerified: StateFlow<Boolean> = _isCardVerified.asStateFlow()

    private val _gameThemeName = MutableStateFlow<String?>(null)
    val gameThemeName: StateFlow<String?> = _gameThemeName.asStateFlow()

    suspend fun load(mode: ViewCardMode) {
        // A card just saved from Create keeps its tiles and marks; only its nameplate needs loading.
        if (mode is ViewCardMode.ViewOwn && mode.cardId == savedCardId) {
            loadOwnCardInfo(mode.cardId)
            return
        }
        savedCardId = null
        tileBounds.clear()
        _tiles.value = null
        _loadError.value = false
        _completedIndices.value = emptySet()
        _tileUploadState.value = emptyMap()
        _cardOwnerInfo.value = null
        _gameThemeName.value = null
        _isCardComplete.value = false
        _isCardVerified.value = false
        val tilesResult =
            when (mode) {
                is ViewCardMode.Create -> {
                    val existingId = repository.incompleteCardIdForTheme(mode.gameTheme.id).getOrNull()
                    if (existingId != null) {
                        _events.tryEmit(ViewCardUiEvent.OpenExistingCard(existingId))
                        return
                    }
                    _gameThemeName.value = mode.gameTheme.name
                    repository.getCardTilesForTheme(mode.gameTheme.id)
                }

                is ViewCardMode.ViewOwn -> {
                    loadOwnCardInfo(mode.cardId)
                    val result = repository.getCardTilesForCard(mode.cardId)
                    loadCompletedTilesWithMedia(mode.cardId)
                    result
                }

                is ViewCardMode.ViewOther -> {
                    repository.getCard(mode.cardId).onSuccess { card ->
                        _gameThemeName.value = card.gameTheme.name
                        _isCardComplete.value = card.isComplete
                        _isCardVerified.value = card.isVerified
                    }
                    val result = repository.getCardTilesForCard(mode.cardId)
                    loadCompletedTilesWithMedia(mode.cardId)
                    repository.getCardOwnerInfo(mode.cardId).onSuccess { _cardOwnerInfo.value = it }
                    result
                }
            }
        tilesResult.fold(
            onSuccess = { _tiles.value = it },
            onFailure = { _loadError.value = true },
        )
    }

    private suspend fun loadOwnCardInfo(cardId: Int) {
        repository.getCard(cardId).onSuccess { card ->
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

    private class Started(
        val cardId: Int,
        val isNew: Boolean,
    )

    // Resolves the card an action applies to, saving a Create card on its first action. Null = can't act.
    private suspend fun startCard(mode: ViewCardMode): Started? =
        when (mode) {
            is ViewCardMode.ViewOwn -> Started(mode.cardId, isNew = false)
            is ViewCardMode.ViewOther -> null
            is ViewCardMode.Create ->
                saveMutex.withLock {
                    savedCardId?.let { return@withLock Started(it, isNew = false) }
                    repository.saveCard(mode.gameTheme.id).fold(
                        onSuccess = { id ->
                            savedCardId = id
                            _completedIndices.value += FREE_SPACE_INDEX
                            Started(id, isNew = true)
                        },
                        onFailure = {
                            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Couldn't start your card, please try again"))
                            null
                        },
                    )
                }
        }

    // Emitted only once the first action lands, so the route swap never reloads over an in-flight mark.
    private fun finishStart(started: Started) {
        if (started.isNew) _events.tryEmit(ViewCardUiEvent.CardStarted(started.cardId))
    }

    // A first action that fails after its save rolls the save back, so no empty card is left behind.
    private suspend fun undoStart(started: Started) {
        if (!started.isNew) return
        repository.deleteCard(started.cardId)
        savedCardId = null
        _completedIndices.value -= FREE_SPACE_INDEX
    }

    suspend fun deleteCard(cardId: Int) {
        val result = repository.deleteCard(cardId)
        if (result.isSuccess) {
            _events.tryEmit(ViewCardUiEvent.CardDeleted)
        } else {
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Failed to delete card, please try again"))
        }
    }

    // Returns whether the change landed.
    suspend fun markTileComplete(
        mode: ViewCardMode,
        tileIndex: Int,
        completed: Boolean,
    ): Boolean {
        val started = startCard(mode) ?: return false
        val previous = _completedIndices.value
        _completedIndices.value = if (completed) previous + tileIndex else previous - tileIndex

        val result = repository.setTileCompleted(started.cardId, tileIndex, completed)
        if (result.isFailure) {
            _completedIndices.value = previous
            undoStart(started)
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Technical issue, please try again later"))
            return false
        }
        finishStart(started)

        repository
            .getCardCompleted(started.cardId)
            .onSuccess { isComplete ->
                _isCardComplete.value = isComplete
                if (isComplete) _events.tryEmit(ViewCardUiEvent.BingoAchieved)
            }
        return true
    }

    private val _events = MutableSharedFlow<ViewCardUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ViewCardUiEvent> = _events.asSharedFlow()

    sealed interface ViewCardUiEvent {
        data class CardStarted(
            val cardId: Int,
        ) : ViewCardUiEvent

        data class OpenExistingCard(
            val cardId: Int,
        ) : ViewCardUiEvent

        data class ErrorMessage(
            val message: String,
        ) : ViewCardUiEvent

        data object BingoAchieved : ViewCardUiEvent

        data object CardDeleted : ViewCardUiEvent
    }

    companion object {
        const val FREE_SPACE_INDEX = 12
    }
}

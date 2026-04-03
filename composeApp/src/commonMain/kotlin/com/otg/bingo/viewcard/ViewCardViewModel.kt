package com.otg.bingo.viewcard

import com.otg.bingo.model.CardTile
import com.otg.bingo.repository.BingoRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class ViewCardViewModel(
    val repository: BingoRepository,
) {
    private val _completedIndices = MutableStateFlow<Set<Int>>(emptySet())
    val completedIndices: StateFlow<Set<Int>> = _completedIndices.asStateFlow()

    // TODO can we inject?
    fun isEditable(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    fun canDelete(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    suspend fun loadTiles(mode: ViewCardMode): Result<List<CardTile>> =
        when (mode) {
            is ViewCardMode.Create ->
                repository.getCardTilesForTheme(mode.gameThemeId) // existing method

            is ViewCardMode.ViewOwn -> {
                val tilesResult = repository.getCardTilesForCard(mode.cardId)
                repository.getCompletedTileIndices(mode.cardId)
                    .onSuccess { _completedIndices.value = it }
                tilesResult
            }

            is ViewCardMode.ViewOther -> repository.getCardTilesForCard(mode.cardId)
        }

    suspend fun playCard(gameThemeId: Int) {
        val result = repository.saveCard(gameThemeId)
        if (result.isSuccess) {
            _events.tryEmit(ViewCardUiEvent.CreateCardSuccessMessage("Card successfully played"))
        } else {
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Technical issue, please try again later"))
        }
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

        repository.getCardCompleted(cardId)
            .onSuccess { isComplete ->
                if (isComplete) _events.tryEmit(ViewCardUiEvent.BingoAchieved)
            }
    }

    private val _events = MutableSharedFlow<ViewCardUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ViewCardUiEvent> = _events.asSharedFlow()

    sealed interface ViewCardUiEvent {
        data class CreateCardSuccessMessage(
            val message: String,
        ) : ViewCardUiEvent

        data class ErrorMessage(
            val message: String,
        ) : ViewCardUiEvent

        data object BingoAchieved : ViewCardUiEvent

        data object CardDeleted : ViewCardUiEvent
    }
}

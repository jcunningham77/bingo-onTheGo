package com.otg.bingo.viewcard

import com.otg.bingo.model.CardTile
import com.otg.bingo.repository.BingoRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class ViewCardViewModel(
    val repository: BingoRepository,
) {
    // TODO can we inject?
    fun isEditable(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    fun canDelete(mode: ViewCardMode) = mode is ViewCardMode.ViewOwn

    suspend fun loadTiles(mode: ViewCardMode): Result<List<CardTile>> =
        when (mode) {
            is ViewCardMode.Create ->
                repository.getCardTiles(mode.gameThemeId) // existing method

            is ViewCardMode.ViewOwn,
            is ViewCardMode.ViewOther,
            -> {
                val cardId =
                    when (mode) {
                        is ViewCardMode.ViewOwn -> mode.cardId
                        is ViewCardMode.ViewOther -> mode.cardId
                        else -> error("unreachable")
                    }
//                repository.getCard(cardId)                   // new method needed
                Result.success(emptyList())
            }
        }

    suspend fun playCard(gameThemeId: Int) {
        val result = repository.playCard(gameThemeId)
        if (result.isSuccess) {
            _events.tryEmit(ViewCardUiEvent.CreateCardSuccessMessage("Card successfully played"))
        } else {
            _events.tryEmit(ViewCardUiEvent.ErrorMessage("Technical issue, please try again later"))
        }
    }

    suspend fun deleteCard(cardId: Int) { // new
    }

    suspend fun markTileComplete(
        tileId: Int,
        completed: Boolean,
    ) { // new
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
    }
}

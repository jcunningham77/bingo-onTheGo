package com.otg.bingo.cards

import com.otg.bingo.model.Card
import com.otg.bingo.repository.BingoRepository
import kotlinx.coroutines.flow.Flow

class ViewCardsViewModel(
    val repository: BingoRepository,
) {
    fun cards(mode: ViewCardsMode): Flow<Result<List<Card>>> =
        when (mode) {
            is ViewCardsMode.ViewOwn -> repository.myCards()
            is ViewCardsMode.ViewOther -> repository.cardsForUser(mode.userId)
        }
}

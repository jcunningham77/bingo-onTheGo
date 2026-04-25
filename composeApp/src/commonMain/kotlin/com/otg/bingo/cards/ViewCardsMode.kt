package com.otg.bingo.cards

sealed interface ViewCardsMode {
    data object ViewOwn : ViewCardsMode

    data class ViewOther(
        val userId: String,
        val username: String,
        val avatarUrl: String?,
    ) : ViewCardsMode
}

package com.otg.bingo.cards

import kotlinx.serialization.Serializable

@Serializable
sealed interface ViewCardsMode {
    @Serializable
    data object ViewOwn : ViewCardsMode

    @Serializable
    data class ViewOther(
        val userId: String,
        val username: String,
        val avatarUrl: String?,
    ) : ViewCardsMode
}

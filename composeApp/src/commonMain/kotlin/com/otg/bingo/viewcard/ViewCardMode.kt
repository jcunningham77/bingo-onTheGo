package com.otg.bingo.viewcard

import com.otg.bingo.model.GameTheme
import kotlinx.serialization.Serializable

@Serializable
sealed interface ViewCardMode {
    @Serializable
    data class Create(
        val gameTheme: GameTheme,
    ) : ViewCardMode

    @Serializable
    data class ViewOwn(
        val cardId: Int,
    ) : ViewCardMode

    @Serializable
    data class ViewOther(
        val cardId: Int,
    ) : ViewCardMode
}

package com.otg.bingo.viewcard

import com.otg.bingo.model.GameTheme

sealed interface ViewCardMode {
    data class Create(
        val gameTheme: GameTheme,
    ) : ViewCardMode

    data class ViewOwn(
        val cardId: Int,
    ) : ViewCardMode

    data class ViewOther(
        val cardId: Int,
    ) : ViewCardMode
}

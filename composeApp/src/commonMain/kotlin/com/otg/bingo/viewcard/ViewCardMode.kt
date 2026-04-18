package com.otg.bingo.viewcard

sealed interface ViewCardMode {
    data class Create(
        val gameThemeId: Int,
        val gameThemeName: String,
    ) : ViewCardMode

    data class ViewOwn(
        val cardId: Int,
    ) : ViewCardMode

    data class ViewOther(
        val cardId: Int,
    ) : ViewCardMode
}

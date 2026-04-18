package com.otg.bingo.createcard.gamethemes

import androidx.compose.runtime.Composable
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.model.GameTheme
import com.otg.bingo.util.loggi

@Composable
fun GameThemeScreen(
    viewModel: GameThemesViewModel = LocalAppComponent.current.gameThemesViewModel,
    onGameThemeSelected: (GameTheme) -> Unit,
) {
    loggi("Composing GameThemeScreen")
    GameThemesPager(
        loadGameThemes = { viewModel.gameThemes() },
        onGameThemeSelected = onGameThemeSelected,
    )
}

package com.otg.bingo.createcard.gamethemes

import androidx.compose.runtime.Composable
import com.otg.bingo.model.GameTheme
import com.otg.bingo.util.loggi
import org.koin.compose.koinInject

@Composable
fun GameThemeScreen(
    viewModel: GameThemesViewModel = koinInject(),
    onGameThemeSelected: (GameTheme) -> Unit,
) {
    loggi("Composing GameThemeScreen")
    GameThemesPager(
        loadGameThemes = { viewModel.gameThemes() },
        onGameThemeSelected = onGameThemeSelected,
    )
}

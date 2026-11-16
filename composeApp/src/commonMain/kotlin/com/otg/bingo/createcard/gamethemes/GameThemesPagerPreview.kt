package com.otg.bingo.createcard.gamethemes

import androidx.compose.runtime.Composable
import com.otg.bingo.model.GameTheme
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

private val samplePreviewGameThemes =
    listOf(
        GameTheme(id = 1, name = "Road Trip", imgUrl = ""),
        GameTheme(id = 2, name = "Holiday Party", imgUrl = ""),
        GameTheme(id = 3, name = "Camping", imgUrl = ""),
    )

@Preview
@Composable
internal fun GameThemesPagerPreview_Light() {
    BingoTheme(darkTheme = false) {
        GameThemesPager(
            loadGameThemes = { Result.success(samplePreviewGameThemes) },
            onGameThemeSelected = {},
        )
    }
}

@Preview
@Composable
internal fun GameThemesPagerPreview_Dark() {
    BingoTheme(darkTheme = true) {
        GameThemesPager(
            loadGameThemes = { Result.success(samplePreviewGameThemes) },
            onGameThemeSelected = {},
        )
    }
}

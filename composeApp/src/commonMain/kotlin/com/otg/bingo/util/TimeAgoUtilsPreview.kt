package com.otg.bingo.util

import androidx.compose.runtime.Composable
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

@Preview
@Composable
internal fun TimeAgoTextPreview_Light() {
    BingoTheme(darkTheme = false) {
        TimeAgoText(createdAt = Clock.System.now() - 3.hours)
    }
}

@Preview
@Composable
internal fun TimeAgoTextPreview_Dark() {
    BingoTheme(darkTheme = true) {
        TimeAgoText(createdAt = Clock.System.now() - 3.hours)
    }
}

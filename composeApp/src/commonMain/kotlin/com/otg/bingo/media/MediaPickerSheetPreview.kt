package com.otg.bingo.media

import androidx.compose.runtime.Composable
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun MediaPickerSheetPreview_Light() {
    BingoTheme(darkTheme = false) {
        MediaPickerSheet(onDismiss = {}, onSourceSelected = {})
    }
}

@Preview
@Composable
internal fun MediaPickerSheetPreview_Dark() {
    BingoTheme(darkTheme = true) {
        MediaPickerSheet(onDismiss = {}, onSourceSelected = {})
    }
}

package com.otg.bingo.viewcard

import androidx.compose.runtime.Composable
import com.otg.bingo.model.CardTile
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

private val sampleTile = CardTile(tileName = "Saw a Rainbow")

@Preview
@Composable
internal fun TileDetailContentPreview_Incomplete_Light() {
    BingoTheme(darkTheme = false) {
        TileDetailContent(tile = sampleTile, isCompleted = false, uploadState = null, canEdit = true)
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_Incomplete_Dark() {
    BingoTheme(darkTheme = true) {
        TileDetailContent(tile = sampleTile, isCompleted = false, uploadState = null, canEdit = true)
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_CompleteWithPhoto_Light() {
    BingoTheme(darkTheme = false) {
        TileDetailContent(
            tile = sampleTile,
            isCompleted = true,
            uploadState = ViewCardViewModel.TileUploadState.Done(publicUrl = "https://example.com/photo.jpg"),
            canEdit = true,
        )
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_CompleteWithPhoto_Dark() {
    BingoTheme(darkTheme = true) {
        TileDetailContent(
            tile = sampleTile,
            isCompleted = true,
            uploadState = ViewCardViewModel.TileUploadState.Done(publicUrl = "https://example.com/photo.jpg"),
            canEdit = true,
        )
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_ConfirmArmed_Light() {
    BingoTheme(darkTheme = false) {
        TileDetailContent(tile = sampleTile, isCompleted = true, uploadState = null, canEdit = true, confirmArmed = true)
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_ConfirmArmed_Dark() {
    BingoTheme(darkTheme = true) {
        TileDetailContent(tile = sampleTile, isCompleted = true, uploadState = null, canEdit = true, confirmArmed = true)
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_OtherPlayer_Light() {
    BingoTheme(darkTheme = false) {
        TileDetailContent(tile = sampleTile, isCompleted = true, uploadState = null, canEdit = false)
    }
}

@Preview
@Composable
internal fun TileDetailContentPreview_OtherPlayer_Dark() {
    BingoTheme(darkTheme = true) {
        TileDetailContent(tile = sampleTile, isCompleted = true, uploadState = null, canEdit = false)
    }
}

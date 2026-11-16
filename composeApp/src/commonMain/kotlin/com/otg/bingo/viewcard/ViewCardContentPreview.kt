package com.otg.bingo.viewcard

import androidx.compose.runtime.Composable
import com.otg.bingo.model.CardTile
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

// NOTE: the top-level ViewCardContent composable is not previewed here — its default
// `viewCardViewModel: ViewCardViewModel = koinInject()` parameter pulls in 4 repository
// dependencies that would need a full fake ViewModel to stub cheaply. Its meaningful
// visual pieces (CardTileItem, CardTileGrid, FreeSpaceTile, CardTileShimmer) are covered
// individually below.

private val samplePreviewTile = CardTile(tileName = "Saw a Rainbow")

// region CardTileItem

@Preview
@Composable
internal fun CardTileItemPreview_Default_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(tile = samplePreviewTile)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Default_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(tile = samplePreviewTile)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Selected_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(tile = samplePreviewTile, isSelected = true)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Selected_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(tile = samplePreviewTile, isSelected = true)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Uploading_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(tile = samplePreviewTile, uploadState = ViewCardViewModel.TileUploadState.Loading)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Uploading_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(tile = samplePreviewTile, uploadState = ViewCardViewModel.TileUploadState.Loading)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Done_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(
            tile = samplePreviewTile,
            uploadState = ViewCardViewModel.TileUploadState.Done(publicUrl = "https://example.com/photo.jpg"),
        )
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Done_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(
            tile = samplePreviewTile,
            uploadState = ViewCardViewModel.TileUploadState.Done(publicUrl = "https://example.com/photo.jpg"),
        )
    }
}

// endregion

// region FreeSpaceTile

@Preview
@Composable
internal fun FreeSpaceTilePreview_Light() {
    BingoTheme(darkTheme = false) {
        FreeSpaceTile()
    }
}

@Preview
@Composable
internal fun FreeSpaceTilePreview_Dark() {
    BingoTheme(darkTheme = true) {
        FreeSpaceTile()
    }
}

// endregion

// region CardTileShimmer

@Preview
@Composable
internal fun CardTileShimmerPreview_Light() {
    BingoTheme(darkTheme = false) {
        CardTileShimmer()
    }
}

@Preview
@Composable
internal fun CardTileShimmerPreview_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileShimmer()
    }
}

// endregion

// region CardTileGrid

private val samplePreviewTiles =
    List(24) { index -> CardTile(tileName = "Tile ${index + 1}") }

@Preview
@Composable
internal fun CardTileGridPreview_Light() {
    BingoTheme(darkTheme = false) {
        CardTileGrid(tiles = samplePreviewTiles, selectedIndices = setOf(2, 7))
    }
}

@Preview
@Composable
internal fun CardTileGridPreview_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileGrid(tiles = samplePreviewTiles, selectedIndices = setOf(2, 7))
    }
}

@Preview
@Composable
internal fun CardTileGridPreview_Loading_Light() {
    BingoTheme(darkTheme = false) {
        CardTileGrid(tiles = null)
    }
}

@Preview
@Composable
internal fun CardTileGridPreview_Loading_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileGrid(tiles = null)
    }
}

// endregion

package com.otg.bingo.viewcard

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.model.CardTile
import com.otg.bingo.model.GameTheme
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

private val samplePreviewTile = CardTile(tileName = "Saw a Rainbow")

private val sampleTileSize = Modifier.width(64.dp)

// region CardTileItem

@Preview
@Composable
internal fun CardTileItemPreview_Default_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(tile = samplePreviewTile, modifier = sampleTileSize, showIcon = false)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Default_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(tile = samplePreviewTile, modifier = sampleTileSize, showIcon = false)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Selected_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(tile = samplePreviewTile, modifier = sampleTileSize, showIcon = false, isSelected = true)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Selected_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(tile = samplePreviewTile, modifier = sampleTileSize, showIcon = false, isSelected = true)
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Uploading_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(
            tile = samplePreviewTile,
            modifier = sampleTileSize,
            showIcon = false,
            uploadState = ViewCardViewModel.TileUploadState.Loading,
        )
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Uploading_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileItem(
            tile = samplePreviewTile,
            modifier = sampleTileSize,
            showIcon = false,
            uploadState = ViewCardViewModel.TileUploadState.Loading,
        )
    }
}

@Preview
@Composable
internal fun CardTileItemPreview_Done_Light() {
    BingoTheme(darkTheme = false) {
        CardTileItem(
            tile = samplePreviewTile,
            modifier = sampleTileSize,
            showIcon = false,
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
            modifier = sampleTileSize,
            showIcon = false,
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
        FreeSpaceTile(modifier = sampleTileSize, showIcon = false)
    }
}

@Preview
@Composable
internal fun FreeSpaceTilePreview_Dark() {
    BingoTheme(darkTheme = true) {
        FreeSpaceTile(modifier = sampleTileSize, showIcon = false)
    }
}

// endregion

// region CardTileShimmer

@Preview
@Composable
internal fun CardTileShimmerPreview_Light() {
    BingoTheme(darkTheme = false) {
        CardTileShimmer(modifier = sampleTileSize, showIcon = false)
    }
}

@Preview
@Composable
internal fun CardTileShimmerPreview_Dark() {
    BingoTheme(darkTheme = true) {
        CardTileShimmer(modifier = sampleTileSize, showIcon = false)
    }
}

// endregion

// region ViewCardBody

private val samplePreviewTiles =
    List(25) { index -> CardTile(tileName = "Tile ${index + 1}") }

private val sampleTheme = GameTheme(id = 1, name = "Carnival", imgUrl = "")

private val sampleOwner = CardOwnerInfo(username = "brave-otter", avatarUrl = null, createdAt = Clock.System.now() - 3.hours)

@Preview
@Composable
internal fun ViewCardBodyPreview_Create_Light() {
    BingoTheme(darkTheme = false) {
        Surface {
            ViewCardBody(mode = ViewCardMode.Create(sampleTheme), tiles = samplePreviewTiles, completedIndices = setOf(12))
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Create_Dark() {
    BingoTheme(darkTheme = true) {
        Surface {
            ViewCardBody(mode = ViewCardMode.Create(sampleTheme), tiles = samplePreviewTiles, completedIndices = setOf(12))
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Own_Light() {
    BingoTheme(darkTheme = false) {
        Surface {
            ViewCardBody(
                mode = ViewCardMode.ViewOwn(1),
                tiles = samplePreviewTiles,
                completedIndices = setOf(2, 7, 12, 18),
                cardOwnerInfo = sampleOwner,
            )
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Own_Dark() {
    BingoTheme(darkTheme = true) {
        Surface {
            ViewCardBody(
                mode = ViewCardMode.ViewOwn(1),
                tiles = samplePreviewTiles,
                completedIndices = setOf(2, 7, 12, 18),
                cardOwnerInfo = sampleOwner,
            )
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Other_Light() {
    BingoTheme(darkTheme = false) {
        Surface {
            ViewCardBody(
                mode = ViewCardMode.ViewOther(1),
                tiles = samplePreviewTiles,
                completedIndices = setOf(0, 6, 12),
                cardOwnerInfo = sampleOwner,
            )
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Other_Dark() {
    BingoTheme(darkTheme = true) {
        Surface {
            ViewCardBody(
                mode = ViewCardMode.ViewOther(1),
                tiles = samplePreviewTiles,
                completedIndices = setOf(0, 6, 12),
                cardOwnerInfo = sampleOwner,
            )
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Loading_Light() {
    BingoTheme(darkTheme = false) {
        Surface {
            ViewCardBody(mode = ViewCardMode.ViewOwn(1), tiles = null)
        }
    }
}

@Preview
@Composable
internal fun ViewCardBodyPreview_Loading_Dark() {
    BingoTheme(darkTheme = true) {
        Surface {
            ViewCardBody(mode = ViewCardMode.ViewOwn(1), tiles = null)
        }
    }
}

// endregion

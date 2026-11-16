package com.otg.bingo.viewcard

import androidx.compose.runtime.Composable
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

private val samplePreviewOwner =
    CardOwnerInfo(
        username = "brave-otter",
        avatarUrl = null,
        createdAt = Clock.System.now() - 3.hours,
    )

// region BingoCardNameplate

@Preview
@Composable
internal fun BingoCardNameplatePreview_Default_Light() {
    BingoTheme(darkTheme = false) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = false, isVerified = false)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_Default_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = false, isVerified = false)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_Complete_Light() {
    BingoTheme(darkTheme = false) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = true, isVerified = false)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_Complete_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = true, isVerified = false)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_Verified_Light() {
    BingoTheme(darkTheme = false) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = false, isVerified = true)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_Verified_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = false, isVerified = true)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_CompleteAndVerified_Light() {
    BingoTheme(darkTheme = false) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = true, isVerified = true)
    }
}

@Preview
@Composable
internal fun BingoCardNameplatePreview_CompleteAndVerified_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCardNameplate(ownerInfo = samplePreviewOwner, isComplete = true, isVerified = true)
    }
}

// endregion

// region BingoCardNameplateShimmer

@Preview
@Composable
internal fun BingoCardNameplateShimmerPreview_Light() {
    BingoTheme(darkTheme = false) {
        BingoCardNameplateShimmer()
    }
}

@Preview
@Composable
internal fun BingoCardNameplateShimmerPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCardNameplateShimmer()
    }
}

// endregion

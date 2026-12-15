package com.otg.bingo.viewcard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

// region BingoCelebrationOverlay (live)

@Preview
@Composable
internal fun BingoCelebrationOverlayLivePreview_Light() {
    // Static thumbnails freeze at the initial frame. Use Android Studio's
    // "Start Interactive Mode" (or Deploy Preview) on this one to actually
    // watch the LaunchedEffect timeline play out.
    BingoTheme(darkTheme = false) {
        BingoCelebrationOverlay(
            onNavigateToLeaderboard = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
internal fun BingoCelebrationOverlayLivePreview_Dark() {
    BingoTheme(darkTheme = true) {
        BingoCelebrationOverlay(
            onNavigateToLeaderboard = {},
            onDismiss = {},
        )
    }
}

// endregion

// region BingoCelebrationAnimationContent

@Preview
@Composable
internal fun BingoCelebrationAnimationPreview_Light() {
    BingoTheme(darkTheme = false) {
        val color = MaterialTheme.colorScheme.primaryContainer
        CelebrationCard {
            BingoCelebrationAnimationContent(
                cellScales = List(9) { 1f },
                cellColors = List(9) { color },
                checkmarkScale = 1f,
                bingoLetterScales = List(6) { 1f },
            )
        }
    }
}

@Preview
@Composable
internal fun BingoCelebrationAnimationPreview_Dark() {
    BingoTheme(darkTheme = true) {
        val color = MaterialTheme.colorScheme.primaryContainer
        CelebrationCard {
            BingoCelebrationAnimationContent(
                cellScales = List(9) { 1f },
                cellColors = List(9) { color },
                checkmarkScale = 1f,
                bingoLetterScales = List(6) { 1f },
            )
        }
    }
}

@Preview
@Composable
internal fun BingoCelebrationAnimationInProgressPreview_Light() {
    BingoTheme(darkTheme = false) {
        val color = MaterialTheme.colorScheme.primaryContainer
        CelebrationCard {
            BingoCelebrationAnimationContent(
                cellScales = List(9) { index -> if (index < 5) 1f else 0f },
                cellColors = List(9) { color },
                checkmarkScale = 0f,
                bingoLetterScales = List(6) { 0f },
            )
        }
    }
}

@Preview
@Composable
internal fun BingoCelebrationAnimationInProgressPreview_Dark() {
    BingoTheme(darkTheme = true) {
        val color = MaterialTheme.colorScheme.primaryContainer
        CelebrationCard {
            BingoCelebrationAnimationContent(
                cellScales = List(9) { index -> if (index < 5) 1f else 0f },
                cellColors = List(9) { color },
                checkmarkScale = 0f,
                bingoLetterScales = List(6) { 0f },
            )
        }
    }
}

// endregion

// region BingoCelebrationPromptContent

@Preview
@Composable
internal fun BingoCelebrationPromptPreview_Light() {
    BingoTheme(darkTheme = false) {
        CelebrationCard {
            BingoCelebrationPromptContent(
                onNavigateToLeaderboard = {},
                onDismiss = {},
            )
        }
    }
}

@Preview
@Composable
internal fun BingoCelebrationPromptPreview_Dark() {
    BingoTheme(darkTheme = true) {
        CelebrationCard {
            BingoCelebrationPromptContent(
                onNavigateToLeaderboard = {},
                onDismiss = {},
            )
        }
    }
}

// endregion

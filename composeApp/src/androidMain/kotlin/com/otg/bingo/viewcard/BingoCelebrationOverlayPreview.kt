package com.otg.bingo.viewcard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.otg.bingo.theme.BingoTheme

@Preview
@Composable
private fun BingoCelebrationOverlayLivePreview() {
    // Static thumbnails freeze at the initial frame. Use Android Studio's
    // "Start Interactive Mode" (or Deploy Preview) on this one to actually
    // watch the LaunchedEffect timeline play out.
    BingoTheme {
        BingoCelebrationOverlay(
            onNavigateToLeaderboard = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun BingoCelebrationAnimationPreview() {
    BingoTheme {
        val color = MaterialTheme.colorScheme.primaryContainer
        BingoCelebrationAnimationContent(
            cellScales = List(9) { 1f },
            cellColors = List(9) { color },
            checkmarkScale = 1f,
            bingoLetterScales = List(6) { 1f },
        )
    }
}

@Preview
@Composable
private fun BingoCelebrationAnimationInProgressPreview() {
    BingoTheme {
        val color = MaterialTheme.colorScheme.primaryContainer
        BingoCelebrationAnimationContent(
            cellScales = List(9) { index -> if (index < 5) 1f else 0f },
            cellColors = List(9) { color },
            checkmarkScale = 0f,
            bingoLetterScales = List(6) { 0f },
        )
    }
}

@Preview
@Composable
private fun BingoCelebrationPromptPreview() {
    BingoTheme {
        BingoCelebrationPromptContent(
            onNavigateToLeaderboard = {},
            onDismiss = {},
        )
    }
}

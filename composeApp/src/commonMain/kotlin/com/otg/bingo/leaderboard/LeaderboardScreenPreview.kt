package com.otg.bingo.leaderboard

import androidx.compose.runtime.Composable
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.theme.BingoTheme
import com.otg.bingo.views.UiState
import org.jetbrains.compose.ui.tooling.preview.Preview

private val samplePreviewUsers =
    listOf(
        LeaderboardUser("1", "brave-otter", null, 5, 3, 80f),
        LeaderboardUser("2", "cosmic-meerkat", null, 2, 0, 33f),
        LeaderboardUser("3", "jazzy-platypus", null, 1, 1, 100f),
    )

// region LeaderboardContent

@Preview
@Composable
internal fun LeaderboardContentPreview_Light() {
    BingoTheme(darkTheme = false) {
        LeaderboardContent(uiState = UiState.Content(samplePreviewUsers))
    }
}

@Preview
@Composable
internal fun LeaderboardContentPreview_Dark() {
    BingoTheme(darkTheme = true) {
        LeaderboardContent(uiState = UiState.Content(samplePreviewUsers))
    }
}

@Preview
@Composable
internal fun LeaderboardContentWithDeltasPreview_Light() {
    BingoTheme(darkTheme = false) {
        LeaderboardContent(
            uiState = UiState.Content(samplePreviewUsers),
            activeDeltasByUser =
                mapOf(
                    "1" to "+1 card · +1 complete",
                    "3" to "+5% avg",
                ),
        )
    }
}

@Preview
@Composable
internal fun LeaderboardContentWithDeltasPreview_Dark() {
    BingoTheme(darkTheme = true) {
        LeaderboardContent(
            uiState = UiState.Content(samplePreviewUsers),
            activeDeltasByUser =
                mapOf(
                    "1" to "+1 card · +1 complete",
                    "3" to "+5% avg",
                ),
        )
    }
}

@Preview
@Composable
internal fun LeaderboardContentPreview_Loading_Light() {
    BingoTheme(darkTheme = false) {
        LeaderboardContent(uiState = UiState.Loading)
    }
}

@Preview
@Composable
internal fun LeaderboardContentPreview_Loading_Dark() {
    BingoTheme(darkTheme = true) {
        LeaderboardContent(uiState = UiState.Loading)
    }
}

// endregion

// region LeaderboardUserRow

@Preview
@Composable
internal fun LeaderboardUserRowPreview_Light() {
    BingoTheme(darkTheme = false) {
        LeaderboardUserRow(user = samplePreviewUsers.first())
    }
}

@Preview
@Composable
internal fun LeaderboardUserRowPreview_Dark() {
    BingoTheme(darkTheme = true) {
        LeaderboardUserRow(user = samplePreviewUsers.first())
    }
}

@Preview
@Composable
internal fun LeaderboardUserRowPreview_WithDelta_Light() {
    BingoTheme(darkTheme = false) {
        LeaderboardUserRow(user = samplePreviewUsers.first(), deltaLabel = "+1 card · +1 complete")
    }
}

@Preview
@Composable
internal fun LeaderboardUserRowPreview_WithDelta_Dark() {
    BingoTheme(darkTheme = true) {
        LeaderboardUserRow(user = samplePreviewUsers.first(), deltaLabel = "+1 card · +1 complete")
    }
}

// endregion

// region FloatingDeltaLabel

@Preview
@Composable
internal fun FloatingDeltaLabelPreview_Light() {
    BingoTheme(darkTheme = false) {
        FloatingDeltaLabel(text = "+1 card · +1 complete")
    }
}

@Preview
@Composable
internal fun FloatingDeltaLabelPreview_Dark() {
    BingoTheme(darkTheme = true) {
        FloatingDeltaLabel(text = "+1 card · +1 complete")
    }
}

// endregion

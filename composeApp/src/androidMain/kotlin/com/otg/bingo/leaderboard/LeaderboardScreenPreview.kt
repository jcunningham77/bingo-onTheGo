package com.otg.bingo.leaderboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.views.UiState

@Preview
@Composable
private fun LeaderboardContentPreview() {
    LeaderboardContent(
        uiState =
            UiState.Content(
                listOf(
                    LeaderboardUser("1", "brave-otter", null, 5, 3, 80f),
                    LeaderboardUser("2", "cosmic-meerkat", null, 2, 0, 33f),
                    LeaderboardUser("3", "jazzy-platypus", null, 1, 1, 100f),
                ),
            ),
    )
}

@Preview
@Composable
private fun LeaderboardContentWithDeltasPreview() {
    LeaderboardContent(
        uiState =
            UiState.Content(
                listOf(
                    LeaderboardUser("1", "brave-otter", null, 5, 3, 80f),
                    LeaderboardUser("2", "cosmic-meerkat", null, 2, 0, 33f),
                    LeaderboardUser("3", "jazzy-platypus", null, 1, 1, 100f),
                ),
            ),
        activeDeltasByUser =
            mapOf(
                "1" to "+1 card · +1 complete",
                "3" to "+5% avg",
            ),
    )
}

@Preview
@Composable
private fun LeaderboardLoadingPreview() {
    LeaderboardContent(uiState = UiState.Loading)
}

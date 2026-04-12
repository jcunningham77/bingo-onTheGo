package com.otg.bingo.leaderboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState

@Composable
fun LeaderboardScreen(
    leaderboardViewModel: LeaderboardViewModel = LocalAppComponent.current.leaderboardViewModel,
) {
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }

    LaunchedEffect(Unit) {
        leaderboardViewModel.leaderboardUsers().collect { result ->
            uiState = result.toUIState()
        }
    }

    LeaderboardContent(uiState = uiState)
}

@Composable
fun LeaderboardContent(uiState: UiState) {
    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(tween(180))
        },
        label = "leaderboard-loading-to-content",
    ) { state ->
        when (state) {
            UiState.Loading ->
                Box(Modifier.fillMaxSize()) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = "Loading...",
                    )
                }

            UiState.Error ->
                Box(Modifier.fillMaxSize()) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = "Error loading leaderboard.",
                    )
                }

            is UiState.Content ->
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.items) { item ->
                        LeaderboardUserRow(item as LeaderboardUser)
                    }
                }
        }
    }
}

@Composable
fun LeaderboardUserRow(user: LeaderboardUser) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.4f),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx(),
                    )
                }.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            modifier =
                Modifier
                    .size(30.dp)
                    .border(1.dp, Color.Black, CircleShape)
                    .clip(CircleShape),
            model = user.avatarUrl,
            contentDescription = "${user.username} avatar",
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            modifier = Modifier.weight(1f),
            text = user.username,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            modifier = Modifier.align(Alignment.Top),
            text = cardSummaryText(user),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun cardSummaryText(user: LeaderboardUser): String {
    val incompleteCount = user.cardCount - user.completedCardCount
    return if (incompleteCount > 0) {
        "${user.cardCount} cards (${user.completedCardCount} complete, ${user.avgProgressPercent.toInt()}% avg)"
    } else {
        "${user.cardCount} cards (${user.completedCardCount} complete)"
    }
}

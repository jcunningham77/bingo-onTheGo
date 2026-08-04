package com.otg.bingo.cards

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.leaderboard.FloatingDeltaLabel
import com.otg.bingo.model.Card
import com.otg.bingo.util.TimeAgoText
import com.otg.bingo.util.loggi
import com.otg.bingo.viewcard.ViewCardDialog
import com.otg.bingo.viewcard.ViewCardMode
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MyCardsScreen(
    onNavigateToLeaderboard: () -> Unit = {},
    viewCardsViewModel: ViewCardsViewModel = LocalAppComponent.current.viewCardsViewModel,
) {
    var viewingCardId by remember { mutableStateOf<Int?>(null) }
    var refreshKey by remember { mutableStateOf(0) }

    viewingCardId?.let { cardId ->
        ViewCardDialog(
            mode = ViewCardMode.ViewOwn(cardId),
            onClose = { viewingCardId = null },
            onCardDeleted = {
                viewingCardId = null
                refreshKey++
            },
            onNavigateToLeaderboard = {
                viewingCardId = null
                onNavigateToLeaderboard()
            },
        )
    }

    // TODO handle 401 from API (signout)
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }
    // Keyed by card id so we can diff incoming realtime updates against the last-seen values.
    var previousCards by remember { mutableStateOf<Map<Int, Card>>(emptyMap()) }
    var activeDeltasByCard by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }

    LaunchedEffect(refreshKey) {
        viewCardsViewModel.cards(ViewCardsMode.ViewOwn).collect { result ->
            val newUiState = result.toUIState()

            // Diff against the previous snapshot — skip on the very first emission
            // (previousCards is empty) to avoid spurious animations on load.
            if (newUiState is UiState.Content && previousCards.isNotEmpty()) {
                val newDeltas = mutableMapOf<Int, String>()
                newUiState.items.filterIsInstance<Card>().forEach { newCard ->
                    val oldCard = previousCards[newCard.id] ?: return@forEach
                    val progressDiff = newCard.percentageCompletion - oldCard.percentageCompletion
                    val label =
                        when {
                            newCard.isComplete && !oldCard.isComplete -> "Complete!"
                            abs(progressDiff) >= 1f -> "${progressDiff.roundToInt().toSignedString()}%"
                            else -> null
                        }
                    if (label != null) newDeltas[newCard.id] = label
                }
                if (newDeltas.isNotEmpty()) activeDeltasByCard = activeDeltasByCard + newDeltas
            }

            if (newUiState is UiState.Content) {
                previousCards = newUiState.items.filterIsInstance<Card>().associateBy { it.id }
            }

            uiState = newUiState
        }
    }

    loggi("MyCardsScreen: uiState = $uiState")

    ViewCardsContent(
        mode = ViewCardsMode.ViewOwn,
        uiState = uiState,
        onCardClick = { card -> viewingCardId = card.id },
        activeDeltasByCard = activeDeltasByCard,
        onDeltaDismissed = { cardId -> activeDeltasByCard = activeDeltasByCard - cardId },
    )
}

private fun Int.toSignedString() = if (this > 0) "+$this" else "$this"

@Composable
fun CardItem(
    card: Card,
    isComplete: Boolean,
    percentageCompletion: Float,
    onClick: () -> Unit,
    deltaLabel: String? = null,
    onDeltaDismissed: () -> Unit = {},
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Box {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
                    .drawBehind {
                        drawLine(
                            color = dividerColor,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .border(width = 2.dp, color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape),
                    model = card.gameTheme.imgUrl,
                    contentScale = Crop,
                    contentDescription = "Theme URI",
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    modifier = Modifier.weight(1f),
                    text = "${card.gameTheme.name} card",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TimeAgoText(
                    card.createdAt,
                    modifier = Modifier.align(Alignment.Top),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val completionProgress = if (isComplete) 100f else percentageCompletion / 100f
                LinearProgressIndicator(
                    progress = { completionProgress },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isComplete) "Complete" else "${percentageCompletion.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        if (isComplete) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }

        // key(deltaLabel) ensures a fresh animation starts whenever the label text
        // changes (e.g. a second update arrives before the first has faded out).
        deltaLabel?.let { label ->
            key(label) {
                FloatingDeltaLabel(
                    text = label,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 8.dp),
                    onDismiss = onDeltaDismissed,
                )
            }
        }
    }
}

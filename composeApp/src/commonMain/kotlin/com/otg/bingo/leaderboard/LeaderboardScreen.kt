package com.otg.bingo.leaderboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.otg.bingo.ads.AdMrecSlot
import com.otg.bingo.cards.ViewCardsDialog
import com.otg.bingo.cards.ViewCardsMode
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.theme.PositiveGreen40
import com.otg.bingo.theme.PositiveGreen80
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun LeaderboardScreen(leaderboardViewModel: LeaderboardViewModel = koinInject()) {
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }
    // Keyed by userId so we can diff incoming updates against the last-seen values.
    var previousUsers by remember { mutableStateOf<Map<String, LeaderboardUser>>(emptyMap()) }
    var activeDeltasByUser by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var viewingUserCards by remember { mutableStateOf<LeaderboardUser?>(null) }

    LaunchedEffect(Unit) {
        leaderboardViewModel.leaderboardUsers().collect { result ->
            val newUiState = result.toUIState()

            // Diff against the previous snapshot — skip on the very first emission
            // (previousUsers is empty) to avoid spurious animations on load.
            if (newUiState is UiState.Content && previousUsers.isNotEmpty()) {
                val newDeltas = mutableMapOf<String, String>()
                newUiState.items.filterIsInstance<LeaderboardUser>().forEach { newUser ->
                    val oldUser = previousUsers[newUser.userId] ?: return@forEach
                    val parts =
                        buildList {
                            val cardDiff = newUser.cardCount - oldUser.cardCount
                            if (cardDiff != 0) {
                                add("${cardDiff.toSignedString()} card${if (abs(cardDiff) != 1) "s" else ""}")
                            }
                            val completedDiff = newUser.completedCardCount - oldUser.completedCardCount
                            if (completedDiff != 0) {
                                add("${completedDiff.toSignedString()} complete")
                            }
                            val progressDiff = newUser.avgProgressPercent - oldUser.avgProgressPercent
                            if (abs(progressDiff) >= 1f) {
                                add("${progressDiff.toInt().toSignedString()}% avg")
                            }
                        }
                    if (parts.isNotEmpty()) newDeltas[newUser.userId] = parts.joinToString(" · ")
                }
                if (newDeltas.isNotEmpty()) activeDeltasByUser = activeDeltasByUser + newDeltas
            }

            if (newUiState is UiState.Content) {
                previousUsers =
                    newUiState.items
                        .filterIsInstance<LeaderboardUser>()
                        .associateBy { it.userId }
            }

            uiState = newUiState
        }
    }

    viewingUserCards?.let { user ->
        ViewCardsDialog(
            mode =
                ViewCardsMode.ViewOther(
                    userId = user.userId,
                    username = user.username,
                    avatarUrl = user.avatarUrl,
                ),
            onClose = { viewingUserCards = null },
        )
    }

    LeaderboardContent(
        uiState = uiState,
        activeDeltasByUser = activeDeltasByUser,
        onDeltaDismissed = { userId -> activeDeltasByUser = activeDeltasByUser - userId },
        onUserClick = { user -> viewingUserCards = user },
    )
}

@Composable
fun LeaderboardContent(
    uiState: UiState,
    activeDeltasByUser: Map<String, String> = emptyMap(),
    onDeltaDismissed: (userId: String) -> Unit = {},
    onUserClick: (LeaderboardUser) -> Unit = {},
) {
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
                // key = userId keeps item identity stable across recompositions so
                // Compose can track which row is which when the list reorders.
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item { AdMrecSlot(screenName = "Leaderboard", modifier = Modifier.fillMaxWidth()) }
                    items(state.items, key = { (it as LeaderboardUser).userId }) { item ->
                        val user = item as LeaderboardUser
                        LeaderboardUserRow(
                            user = user,
                            deltaLabel = activeDeltasByUser[user.userId],
                            onDeltaDismissed = { onDeltaDismissed(user.userId) },
                            onClick = { onUserClick(user) },
                        )
                    }
                }
        }
    }
}

@Composable
fun LeaderboardUserRow(
    user: LeaderboardUser,
    deltaLabel: String? = null,
    onDeltaDismissed: () -> Unit = {},
    onClick: () -> Unit = {},
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    Box {
        Row(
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                modifier =
                    Modifier
                        .size(30.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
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

        // key(deltaLabel) ensures a fresh animation starts whenever the label text
        // changes (e.g. a second update arrives before the first has faded out).
        deltaLabel?.let { label ->
            key(label) {
                FloatingDeltaLabel(
                    text = label,
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp),
                    onDismiss = onDeltaDismissed,
                )
            }
        }
    }
}

/**
 * A label that rises and fades out, used to show the delta between two leaderboard
 * snapshots (e.g. "+1 card · +1 complete").
 *
 * The animation: translates upward over 1 000 ms while staying opaque, then fades
 * out over 600 ms. Calls [onDismiss] when done so the parent can clear the entry.
 */
@Composable
fun FloatingDeltaLabel(
    text: String,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
) {
    val yOffset = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(text) {
        // Rise and fade concurrently; rise is slightly longer so the label is still
        // moving when it becomes invisible.
        launch {
            yOffset.animateTo(
                targetValue = -48f,
                animationSpec = tween(durationMillis = 1_000, easing = EaseOut),
            )
        }
        delay(600)
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 500),
        )
        onDismiss()
    }

    Text(
        text = text,
        modifier =
            modifier
                .offset { IntOffset(0, yOffset.value.roundToInt()) }
                .alpha(alpha.value),
        color = if (isSystemInDarkTheme()) PositiveGreen80 else PositiveGreen40,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
    )
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

private fun cardSummaryText(user: LeaderboardUser): String {
    val incompleteCount = user.cardCount - user.completedCardCount
    return if (incompleteCount > 0) {
        "${user.cardCount} cards (${user.completedCardCount} complete, ${user.avgProgressPercent.toInt()}% avg)"
    } else {
        "${user.cardCount} cards (${user.completedCardCount} complete)"
    }
}

private fun Int.toSignedString() = if (this > 0) "+$this" else "$this"

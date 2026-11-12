package com.otg.bingo.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.otg.bingo.ads.AdMrecSlot
import com.otg.bingo.model.Card
import com.otg.bingo.views.UiState
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.bingo_empty
import org.jetbrains.compose.resources.painterResource

@Composable
fun ViewCardsContent(
    mode: ViewCardsMode,
    uiState: UiState,
    onCardClick: (Card) -> Unit,
    activeDeltasByCard: Map<Int, String> = emptyMap(),
    onDeltaDismissed: (cardId: Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(tween(180))
        },
        label = "view-cards-loading-to-content",
        modifier = modifier,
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
                        text = "Error loading cards.",
                    )
                }

            is UiState.Content ->
                Column(modifier = Modifier.fillMaxSize()) {
                    if (mode is ViewCardsMode.ViewOther) {
                        UserHeader(mode = mode)
                        HorizontalDivider()
                    }
                    if (state.items.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.bingo_empty),
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                contentDescription = "No bingo cards",
                            )
                            Text(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                text = "No cards to see...",
                            )
                        }
                    } else {
                        // key = card.id keeps item identity stable across recompositions so
                        // Compose can track which row is which when a realtime update lands.
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            if (mode is ViewCardsMode.ViewOwn) {
                                item { AdMrecSlot(screenName = "MyCards", modifier = Modifier.fillMaxWidth()) }
                            }
                            items(state.items, key = { (it as Card).id }) { item ->
                                val card = item as Card
                                CardItem(
                                    card = card,
                                    isComplete = card.isComplete,
                                    percentageCompletion = card.percentageCompletion,
                                    onClick = { onCardClick(card) },
                                    deltaLabel = activeDeltasByCard[card.id],
                                    onDeltaDismissed = { onDeltaDismissed(card.id) },
                                )
                            }
                        }
                    }
                }
        }
    }
}

@Composable
private fun UserHeader(mode: ViewCardsMode.ViewOther) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (mode.avatarUrl != null) {
            AsyncImage(
                modifier =
                    Modifier
                        .size(40.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clip(CircleShape),
                model = mode.avatarUrl,
                contentDescription = "${mode.username} avatar",
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = mode.username,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

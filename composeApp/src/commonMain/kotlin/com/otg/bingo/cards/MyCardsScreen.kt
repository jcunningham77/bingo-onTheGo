package com.otg.bingo.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.model.Card
import com.otg.bingo.util.loggi
import com.otg.bingo.viewcard.ViewCardDialog
import com.otg.bingo.viewcard.ViewCardMode
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.bingo_empty
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@Composable
fun MyCardsScreen(myCardsViewModel: MyCardsViewModel = LocalAppComponent.current.myCardsViewModel) {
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
        )
    }

    // TODO handle 401 from API (signout)
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }

    LaunchedEffect(refreshKey) {
        myCardsViewModel.myCards().collect { result ->
            uiState = result.toUIState()
        }
    }

    loggi("MyCardsScreen: uiState = $uiState")

    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(tween(180))
        },
        label = "loading-to-content",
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
                        "Error loading data...",
                    )
                }

            is UiState.Content ->
                if (state.items.isEmpty()) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        Image(
                            painter = painterResource(Res.drawable.bingo_empty),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            contentDescription = "No bingo cards",
                        )

                        Text(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            text = "No cards to see... \n\nPlease create new Bingo Cards!",
                        )
                    }
                } else {
                    Box(Modifier.fillMaxSize()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(state.items) { savedCard ->
                                val card = savedCard as Card
                                CardItem(
                                    card = card,
                                    isComplete = card.isComplete,
                                    percentageCompletion = card.percentageCompletion,
                                    onClick = { viewingCardId = card.id },
                                )
                            }
                        }
                    }
                }
        }
    }
}

@Composable
fun CardItem(
    card: Card,
    isComplete: Boolean,
    percentageCompletion: Float,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .drawBehind {
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.4f),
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
            LinearProgressIndicator(
                progress = { percentageCompletion / 100f },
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
}

@Composable
fun rememberNow(interval: Duration): Instant {
    var now by remember { mutableStateOf(Clock.System.now()) }

    LaunchedEffect(interval) {
        while (true) {
            delay(interval)
            now = Clock.System.now()
        }
    }

    return now
}

fun Instant.timeAgo(now: Instant): String {
    val diff = now - this

    if (diff < 30.seconds) return "Just now"
    if (diff < 1.minutes) return "${diff.inWholeSeconds}s"
    if (diff < 1.hours) return "${diff.inWholeMinutes}m"
    if (diff < 1.days) return "${diff.inWholeHours}h"

    val local = this.toLocalDateTime(TimeZone.currentSystemDefault())

    if (diff < 7.days) {
        val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return weekdays[local.dayOfWeek.ordinal]
    }

    val months =
        listOf(
            "Jan",
            "Feb",
            "Mar",
            "Apr",
            "May",
            "Jun",
            "Jul",
            "Aug",
            "Sep",
            "Oct",
            "Nov",
            "Dec",
        )

    return "${months[local.monthNumber - 1]} ${local.dayOfMonth}"
}

fun Instant.refreshInterval(now: Instant): Duration {
    val diff = now - this

    return when {
        diff < 30.seconds -> 30.seconds
        diff < 1.minutes -> 1.seconds
        diff < 1.hours -> 1.minutes
        diff < 1.days -> 1.hours
        else -> Duration.INFINITE
    }
}

@Composable
fun TimeAgoText(
    createdAt: Instant,
    modifier: Modifier,
) {
    val firstNow = Clock.System.now()
    val interval = createdAt.refreshInterval(firstNow)

    val now =
        if (interval.isInfinite()) {
            firstNow
        } else {
            rememberNow(interval)
        }

    Text(
        modifier = modifier,
        text = createdAt.timeAgo(now),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

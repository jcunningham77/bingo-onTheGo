package com.otg.bingo.cards

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.otg.bingo.model.Card
import com.otg.bingo.util.loggi
import com.otg.bingo.viewcard.ViewCardDialog
import com.otg.bingo.viewcard.ViewCardMode
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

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

    LaunchedEffect(refreshKey) {
        viewCardsViewModel.cards(ViewCardsMode.ViewOwn).collect { result ->
            uiState = result.toUIState()
        }
    }

    loggi("MyCardsScreen: uiState = $uiState")

    ViewCardsContent(
        mode = ViewCardsMode.ViewOwn,
        uiState = uiState,
        onCardClick = { card -> viewingCardId = card.id },
    )
}

@Composable
fun CardItem(
    card: Card,
    isComplete: Boolean,
    percentageCompletion: Float,
    onClick: () -> Unit,
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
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

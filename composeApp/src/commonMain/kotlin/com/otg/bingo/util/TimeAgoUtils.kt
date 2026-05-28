package com.otg.bingo.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

    return "${months[local.month.ordinal]} ${local.day}"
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

@Composable
fun TimeAgoText(
    createdAt: Instant,
    modifier: Modifier = Modifier,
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

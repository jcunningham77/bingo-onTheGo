package com.otg.bingo.cards

import androidx.compose.runtime.Composable
import com.otg.bingo.model.Card
import com.otg.bingo.model.GameTheme
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

// NOTE: MyCardsScreen itself is not previewed — its default
// `viewCardsViewModel: ViewCardsViewModel = koinInject()` parameter and LaunchedEffect-driven
// realtime card loading need a full fake ViewModel/repository to stub cheaply. Its stateless
// child composables (CardItem here, ViewCardsContent in ViewCardsContentPreview.kt) are
// covered individually instead.

private val samplePreviewCard =
    Card(
        id = 1,
        createdAt = Clock.System.now() - 3.hours,
        gameTheme = GameTheme(id = 1, name = "Road Trip", imgUrl = ""),
        percentageCompletion = 40f,
        isComplete = false,
        isVerified = false,
    )

@Preview
@Composable
internal fun CardItemPreview_Light() {
    BingoTheme(darkTheme = false) {
        CardItem(
            card = samplePreviewCard,
            isComplete = samplePreviewCard.isComplete,
            percentageCompletion = samplePreviewCard.percentageCompletion,
            onClick = {},
        )
    }
}

@Preview
@Composable
internal fun CardItemPreview_Dark() {
    BingoTheme(darkTheme = true) {
        CardItem(
            card = samplePreviewCard,
            isComplete = samplePreviewCard.isComplete,
            percentageCompletion = samplePreviewCard.percentageCompletion,
            onClick = {},
        )
    }
}

@Preview
@Composable
internal fun CardItemPreview_Complete_Light() {
    BingoTheme(darkTheme = false) {
        CardItem(
            card = samplePreviewCard.copy(isComplete = true, percentageCompletion = 100f),
            isComplete = true,
            percentageCompletion = 100f,
            onClick = {},
        )
    }
}

@Preview
@Composable
internal fun CardItemPreview_Complete_Dark() {
    BingoTheme(darkTheme = true) {
        CardItem(
            card = samplePreviewCard.copy(isComplete = true, percentageCompletion = 100f),
            isComplete = true,
            percentageCompletion = 100f,
            onClick = {},
        )
    }
}

@Preview
@Composable
internal fun CardItemPreview_WithDelta_Light() {
    BingoTheme(darkTheme = false) {
        CardItem(
            card = samplePreviewCard,
            isComplete = samplePreviewCard.isComplete,
            percentageCompletion = samplePreviewCard.percentageCompletion,
            onClick = {},
            deltaLabel = "+5%",
        )
    }
}

@Preview
@Composable
internal fun CardItemPreview_WithDelta_Dark() {
    BingoTheme(darkTheme = true) {
        CardItem(
            card = samplePreviewCard,
            isComplete = samplePreviewCard.isComplete,
            percentageCompletion = samplePreviewCard.percentageCompletion,
            onClick = {},
            deltaLabel = "+5%",
        )
    }
}

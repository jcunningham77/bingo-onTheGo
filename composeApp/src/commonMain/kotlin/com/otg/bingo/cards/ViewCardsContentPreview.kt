package com.otg.bingo.cards

import androidx.compose.runtime.Composable
import com.otg.bingo.model.Card
import com.otg.bingo.model.GameTheme
import com.otg.bingo.theme.BingoTheme
import com.otg.bingo.views.UiState
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

// NOTE: these previews use ViewCardsMode.ViewOther rather than ViewOwn — ViewOwn's content
// path composes an AdMrecSlot (koinInject-backed) as the first LazyColumn item, which would
// crash outside a running Koin application. ViewOther exercises the same card-list rendering
// without that dependency.

private val samplePreviewCards =
    listOf(
        Card(
            id = 1,
            createdAt = Clock.System.now() - 3.hours,
            gameTheme = GameTheme(id = 1, name = "Road Trip", imgUrl = ""),
            percentageCompletion = 40f,
        ),
        Card(
            id = 2,
            // Under 24h renders "Nh"; 1-7 days renders a weekday, which changes daily and breaks the golden.
            createdAt = Clock.System.now() - 20.hours,
            gameTheme = GameTheme(id = 2, name = "Holiday Party", imgUrl = ""),
            percentageCompletion = 100f,
            isComplete = true,
            isVerified = true,
        ),
    )

private val samplePreviewMode = ViewCardsMode.ViewOther(userId = "1", username = "brave-otter", avatarUrl = null)

@Preview
@Composable
internal fun ViewCardsContentPreview_Light() {
    BingoTheme(darkTheme = false) {
        ViewCardsContent(
            mode = samplePreviewMode,
            uiState = UiState.Content(samplePreviewCards),
            onCardClick = {},
        )
    }
}

@Preview
@Composable
internal fun ViewCardsContentPreview_Dark() {
    BingoTheme(darkTheme = true) {
        ViewCardsContent(
            mode = samplePreviewMode,
            uiState = UiState.Content(samplePreviewCards),
            onCardClick = {},
        )
    }
}

@Preview
@Composable
internal fun ViewCardsContentPreview_Empty_Light() {
    BingoTheme(darkTheme = false) {
        ViewCardsContent(
            mode = samplePreviewMode,
            uiState = UiState.Content(emptyList()),
            onCardClick = {},
        )
    }
}

@Preview
@Composable
internal fun ViewCardsContentPreview_Empty_Dark() {
    BingoTheme(darkTheme = true) {
        ViewCardsContent(
            mode = samplePreviewMode,
            uiState = UiState.Content(emptyList()),
            onCardClick = {},
        )
    }
}

@Preview
@Composable
internal fun ViewCardsContentPreview_Loading_Light() {
    BingoTheme(darkTheme = false) {
        ViewCardsContent(mode = samplePreviewMode, uiState = UiState.Loading, onCardClick = {})
    }
}

@Preview
@Composable
internal fun ViewCardsContentPreview_Loading_Dark() {
    BingoTheme(darkTheme = true) {
        ViewCardsContent(mode = samplePreviewMode, uiState = UiState.Loading, onCardClick = {})
    }
}

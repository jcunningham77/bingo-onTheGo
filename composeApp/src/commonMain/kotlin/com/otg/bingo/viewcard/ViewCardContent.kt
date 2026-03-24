package com.otg.bingo.viewcard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.icons.toIcon
import com.otg.bingo.icons.toPainter
import com.otg.bingo.model.CardTile
import com.otg.bingo.navigation.SystemBackHandler
import com.otg.bingo.util.loggi
import com.otg.bingo.views.ThemedText
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun ViewCardContent(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    viewCardViewModel: ViewCardViewModel = LocalAppComponent.current.viewCardViewModel,
) {
    val playCardScope = rememberCoroutineScope()

    // TODO should be in Dialog?
    SystemBackHandler(onBack = onClose)

    Box(modifier = Modifier.wrapContentSize()) {
        // region events
        LaunchedEffect(viewCardViewModel) {
            viewCardViewModel.events.collect { event ->
                when (event) {
                    is ViewCardViewModel.ViewCardUiEvent.CreateCardSuccessMessage -> {
                        launch {
                            withTimeoutOrNull(1000) {
                                loggi("showing success snackbar")
                                snackbarHostState.showSnackbar(event.message)
                            }
                            onCreateCardSuccess()
                            onClose()
                        }
                    }

                    is ViewCardViewModel.ViewCardUiEvent.ErrorMessage ->
                        snackbarHostState.showSnackbar(event.message)
                }
            }
        }
        // endregion events

        // region state
        var cardTilesResult by remember { mutableStateOf<Result<List<CardTile>>>(Result.success(emptyList())) }

        LaunchedEffect(Unit) {
            cardTilesResult = viewCardViewModel.loadTiles(mode)
        }

        val uiState: UiState = cardTilesResult.toUIState()

        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.98f)) togetherWith fadeOut(tween(180))
            },
            label = "loading-to-content",
        ) { state ->
            when (state) {
                UiState.Loading ->
                    Box(Modifier.padding(32.dp)) {
                        ThemedText(
                            modifier = Modifier.align(Alignment.Center),
                            text = "Loading...",
                        )
                    }

                UiState.Error ->
                    Box(Modifier.padding(32.dp)) {
                        ThemedText(
                            "Error loading data...",
                        )
                    }

                is UiState.Content ->

                    Column(modifier = Modifier.wrapContentSize()) {
                        CardTileGrid(state.items.filterIsInstance<CardTile>())
                        if (mode is ViewCardMode.Create) {
                            Button(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                onClick = {
                                    playCardScope.launch {
                                        viewCardViewModel.playCard(mode.gameThemeId)
                                    }
                                },
                            ) {
                                Text("Play card!")
                            }
                        }
                    }
            }
        }
    }
}

@Composable
fun CardTileGrid(
    tiles: List<CardTile>,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        modifier = Modifier.height(320.dp),
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(tiles.take(9)) { tile ->
            CardTileItem(tile = tile)
        }
    }
}

@Composable
fun CardTileItem(tile: CardTile) {
    Column(
        modifier =
            Modifier
                .aspectRatio(1f) // Makes it square
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.medium,
                ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = {
            Icon(
                modifier = Modifier.size(50.dp),
                painter = tile.toIcon().toPainter(),
                contentDescription = "Ferris Wheel",
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = tile.tileName,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        },
    )
}

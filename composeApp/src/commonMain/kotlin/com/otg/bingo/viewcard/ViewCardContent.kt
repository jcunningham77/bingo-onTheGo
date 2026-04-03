package com.otg.bingo.viewcard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun ViewCardContent(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: () -> Unit = {},
    onCardDeleted: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
    viewCardViewModel: ViewCardViewModel = LocalAppComponent.current.viewCardViewModel,
) {
    val playCardScope = rememberCoroutineScope()

    // TODO should be in Dialog?
    SystemBackHandler(onBack = onClose)

    Box(modifier = modifier.wrapContentSize()) {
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

                    is ViewCardViewModel.ViewCardUiEvent.BingoAchieved ->
                        snackbarHostState.showSnackbar("Bingo!")

                    is ViewCardViewModel.ViewCardUiEvent.CardDeleted -> onCardDeleted()
                }
            }
        }
        // endregion events

        // region state
        var selectedIndices by remember { mutableStateOf(emptySet<Int>()) }
        val completedIndices by viewCardViewModel.completedIndices.collectAsState()
        var cardTilesResult by remember { mutableStateOf<Result<List<CardTile>>>(Result.success(emptyList())) }
        var showDeleteConfirmation by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            cardTilesResult = viewCardViewModel.loadTiles(mode)
        }

        val uiState: UiState = cardTilesResult.toUIState()

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text("Delete Card") },
                text = { Text("Are you sure you want to delete this card? This cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirmation = false
                            if (mode is ViewCardMode.ViewOwn) {
                                playCardScope.launch { viewCardViewModel.deleteCard(mode.cardId) }
                            }
                        },
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text("Cancel")
                    }
                },
            )
        }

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
                        Text(
                            modifier = Modifier.align(Alignment.Center),
                            text = "Loading...",
                        )
                    }

                UiState.Error ->
                    Box(Modifier.padding(32.dp)) {
                        Text(
                            "Error loading data...",
                        )
                    }

                is UiState.Content ->

                    Column(modifier = Modifier.wrapContentSize()) {
                        CardTileGrid(
                            tiles = state.items.filterIsInstance<CardTile>(),
                            selectedIndices = if (mode is ViewCardMode.ViewOwn) completedIndices else selectedIndices,
                            onTileClick = { index ->
                                if (mode is ViewCardMode.ViewOwn) {
                                    playCardScope.launch {
                                        viewCardViewModel.markTileComplete(mode.cardId, index, index !in completedIndices)
                                    }
                                } else {
                                    selectedIndices =
                                        if (index in selectedIndices) selectedIndices - index else selectedIndices + index
                                }
                            },
                        )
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
                        if (mode is ViewCardMode.ViewOwn) {
                            Button(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                ),
                                onClick = { showDeleteConfirmation = true },
                            ) {
                                Text("Delete card")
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
    selectedIndices: Set<Int> = emptySet(),
    onTileClick: (index: Int) -> Unit = {},
) {
    LazyVerticalGrid(
        modifier = Modifier.height(320.dp),
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(tiles.take(9)) { index, tile ->
            CardTileItem(
                tile = tile,
                isSelected = index in selectedIndices,
                onClick = { onTileClick(index) },
            )
        }
    }
}

@Composable
fun CardTileItem(
    tile: CardTile,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Column(
        modifier =
            Modifier
                .aspectRatio(1f)
                .background(backgroundColor, MaterialTheme.shapes.medium)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.medium,
                ).clickable { onClick() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = {
            Icon(
                modifier = Modifier.size(50.dp),
                painter = tile.toIcon().toPainter(),
                contentDescription = tile.tileName,
                tint = contentColor,
            )
            Text(
                text = tile.tileName,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                modifier = Modifier.padding(top = 8.dp),
            )
        },
    )
}

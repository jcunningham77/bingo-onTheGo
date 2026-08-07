package com.otg.bingo.viewcard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.icons.toIcon
import com.otg.bingo.icons.toPainter
import com.otg.bingo.media.MediaPickerSheet
import com.otg.bingo.media.rememberMediaPicker
import com.otg.bingo.model.CardTile
import com.otg.bingo.navigation.SystemBackHandler
import com.otg.bingo.util.loggi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun ViewCardContent(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: (cardId: Int) -> Unit = {},
    onCardDeleted: () -> Unit = {},
    onBingoAchieved: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
    viewCardViewModel: ViewCardViewModel = LocalAppComponent.current.viewCardViewModel,
) {
    val playCardScope = rememberCoroutineScope()
    val tileUploadState by viewCardViewModel.tileUploadState.collectAsState()
    val cardOwnerInfo by viewCardViewModel.cardOwnerInfo.collectAsState()

    var longPressedTileIndex by remember { mutableStateOf<Int?>(null) }
    var showMediaSheet by remember { mutableStateOf(false) }

    val mediaPicker =
        rememberMediaPicker { bytes ->
            val capturedIndex = longPressedTileIndex ?: return@rememberMediaPicker
            longPressedTileIndex = null
            if (bytes != null && mode is ViewCardMode.ViewOwn) {
                playCardScope.launch {
                    viewCardViewModel.uploadTileMedia(mode.cardId, capturedIndex, bytes)
                }
            }
        }

    // TODO should be in Dialog?
    SystemBackHandler(onBack = onClose)

    Box(modifier = modifier.fillMaxSize()) {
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
                            onCreateCardSuccess(event.cardId)
                        }
                    }

                    is ViewCardViewModel.ViewCardUiEvent.ErrorMessage ->
                        snackbarHostState.showSnackbar(event.message)

                    is ViewCardViewModel.ViewCardUiEvent.BingoAchieved ->
                        onBingoAchieved()

                    is ViewCardViewModel.ViewCardUiEvent.CardDeleted -> onCardDeleted()
                }
            }
        }
        // endregion events

        // region state
        var selectedIndices by remember { mutableStateOf(emptySet<Int>()) }
        val completedIndices by viewCardViewModel.completedIndices.collectAsState()

        var tiles by remember { mutableStateOf<List<CardTile>?>(null) }
        var loadError by remember { mutableStateOf(false) }
        var showDeleteConfirmation by remember { mutableStateOf(false) }

        LaunchedEffect(mode) {
            tiles = null
            loadError = false
            val result = viewCardViewModel.loadTiles(mode)
            result.fold(
                onSuccess = { tiles = it },
                onFailure = { loadError = true },
            )
        }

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

        val isCardComplete by viewCardViewModel.isCardComplete.collectAsState()
        val isCardVerified by viewCardViewModel.isCardVerified.collectAsState()
        val appConfig by viewCardViewModel.appConfig.collectAsState()

        if (loadError) {
            Box(Modifier.padding(32.dp)) {
                Text("Error loading data...")
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                if (mode !is ViewCardMode.Create) {
                    val info = cardOwnerInfo
                    if (info != null) {
                        BingoCardNameplate(
                            ownerInfo = info,
                            isComplete = isCardComplete,
                            isVerified = isCardVerified,
                        )
                    } else {
                        BingoCardNameplateShimmer()
                    }
                }
                CardTileGrid(
                    tiles = tiles,
                    showIcon = appConfig.showTileIcons,
                    selectedIndices = if (mode is ViewCardMode.Create) selectedIndices else completedIndices,
                    tileUploadState = tileUploadState,
                    onTileClick = { index ->
                        if (mode is ViewCardMode.ViewOwn && index != 12) {
                            playCardScope.launch {
                                viewCardViewModel.markTileComplete(mode.cardId, index, index !in completedIndices)
                            }
                        }
                    },
                    onTileLongClick = { index ->
                        if (mode is ViewCardMode.ViewOwn && index != 12) {
                            longPressedTileIndex = index
                            showMediaSheet = true
                        }
                    },
                )
                val hasExistingIncompleteCard by viewCardViewModel.hasExistingIncompleteCard.collectAsState()
                if (mode is ViewCardMode.Create && tiles != null) {
                    if (hasExistingIncompleteCard) {
                        Text(
                            text = "Finish your existing ${mode.gameTheme.name} card before playing again",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier =
                                Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(horizontal = 24.dp, vertical = 8.dp),
                        )
                    } else {
                        Button(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            onClick = {
                                playCardScope.launch {
                                    viewCardViewModel.playCard(mode.gameTheme.id)
                                }
                            },
                        ) {
                            Text(text = "Play card!", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                } else if (mode is ViewCardMode.ViewOwn && tiles != null) {
                    Text(
                        text = "Long-press a tile to upload photo proof!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier =
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                    )
                    TextButton(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        colors =
                            ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                        onClick = { showDeleteConfirmation = true },
                    ) {
                        Text(
                            "Delete card",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }

    if (showMediaSheet) {
        MediaPickerSheet(
            onDismiss = { showMediaSheet = false },
            onSourceSelected = { source ->
                showMediaSheet = false
                mediaPicker.launch(source)
            },
        )
    }
}

@Composable
fun CardTileGrid(
    tiles: List<CardTile>?,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
    selectedIndices: Set<Int> = emptySet(),
    tileUploadState: Map<Int, ViewCardViewModel.TileUploadState> = emptyMap(),
    onTileClick: (index: Int) -> Unit = {},
    onTileLongClick: (index: Int) -> Unit = {},
) {
    Column(
        modifier = modifier.padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(5) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(5) { col ->
                    val index = row * 5 + col
                    val isFreeSpace = index == 12
                    val tile = tiles?.getOrNull(index)
                    AnimatedContent(
                        targetState = tile,
                        modifier = Modifier.weight(1f),
                        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
                        label = "tile-$index",
                    ) { animatedTile ->
                        if (animatedTile == null) {
                            CardTileShimmer(showIcon = showIcon)
                        } else if (isFreeSpace) {
                            FreeSpaceTile(showIcon = showIcon)
                        } else {
                            CardTileItem(
                                tile = animatedTile,
                                isSelected = index in selectedIndices,
                                showIcon = showIcon,
                                uploadState = tileUploadState[index],
                                onClick = { onTileClick(index) },
                                onLongClick = { onTileLongClick(index) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FreeSpaceTile(
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
) {
    Surface(
        modifier = modifier.aspectRatio(if (showIcon) 3f / 5f else 1f),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "FREE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun CardTileShimmer(
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "shimmer-alpha",
    )
    Box(
        modifier =
            modifier
                .aspectRatio(if (showIcon) 3f / 5f else 1f)
                .background(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    shape = MaterialTheme.shapes.medium,
                ).border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = alpha),
                    shape = MaterialTheme.shapes.medium,
                ),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardTileItem(
    tile: CardTile,
    isSelected: Boolean = false,
    showIcon: Boolean = true,
    uploadState: ViewCardViewModel.TileUploadState? = null,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val hasPhoto = uploadState is ViewCardViewModel.TileUploadState.Done
    var showFullScreenPhoto by remember { mutableStateOf(false) }

    Box(modifier = Modifier.aspectRatio(if (showIcon) 3f / 5f else 1f)) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = MaterialTheme.shapes.medium,
            color = backgroundColor,
            contentColor = contentColor,
            shadowElevation = 4.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .matchParentSize()
                        .combinedClickable(onClick = onClick, onLongClick = onLongClick),
                verticalArrangement = if (hasPhoto) Arrangement.Bottom else Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!hasPhoto && showIcon) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = tile.toIcon().toPainter(),
                        contentDescription = tile.tileName,
                        tint = contentColor,
                    )
                }
                // Shrinking to fit rather than wrapping avoids Compose force-breaking a long
                // word mid-character (e.g. "Umbrell" / "a"). maxLines is capped to the word
                // count so a size that still requires an in-word break overflows the line
                // budget and gets rejected in favor of a smaller size where every word fits
                // on its own line.
                // FIXME switch to style = style.copy(hyphens = Hyphens.Auto) instead once
                // Compose Multiplatform supports automatic hyphenation on iOS:
                // https://github.com/JetBrains/compose-multiplatform/issues/4792
                val tileWordCount =
                    tile.tileName
                        .trim()
                        .split(" ")
                        .size
                Text(
                    text = tile.tileName,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = MaterialTheme.typography.labelSmall.fontSize),
                    modifier =
                        Modifier.padding(
                            start = 4.dp,
                            end = 4.dp,
                            top = if (hasPhoto) 0.dp else 4.dp,
                            bottom = if (hasPhoto) 4.dp else 2.dp,
                        ),
                    textAlign = TextAlign.Center,
                    maxLines = tileWordCount,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        when (uploadState) {
            is ViewCardViewModel.TileUploadState.Loading ->
                CircularProgressIndicator(
                    modifier =
                        Modifier
                            .fillMaxSize(0.72f)
                            .align(Alignment.Center),
                    strokeWidth = 4.dp,
                )
            is ViewCardViewModel.TileUploadState.Done -> {
                AsyncImage(
                    model = uploadState.publicUrl,
                    contentDescription = "Photo proof",
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.667f)
                            .padding(3.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .align(Alignment.TopCenter)
                            .combinedClickable(
                                onClick = { showFullScreenPhoto = true },
                                onLongClick = onLongClick,
                            ),
                )
                if (uploadState.isVerified) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Verified",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .size(14.dp)
                                .align(Alignment.TopEnd)
                                .padding(2.dp),
                    )
                }
            }
            null -> Unit
        }
    }

    if (showFullScreenPhoto && uploadState is ViewCardViewModel.TileUploadState.Done) {
        AlertDialog(
            onDismissRequest = { showFullScreenPhoto = false },
            confirmButton = {
                TextButton(onClick = { showFullScreenPhoto = false }) {
                    Text("Close")
                }
            },
            text = {
                AsyncImage(
                    model = uploadState.publicUrl,
                    contentDescription = "Photo proof",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
        )
    }
}

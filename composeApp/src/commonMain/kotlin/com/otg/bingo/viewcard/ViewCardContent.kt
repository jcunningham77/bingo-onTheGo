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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.otg.bingo.icons.toIcon
import com.otg.bingo.icons.toPainter
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.model.CardTile
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

// Wires the card body to ViewCardViewModel: loads the card for [mode] and routes its events.
@Composable
fun ViewCardContent(
    mode: ViewCardMode,
    onCardStarted: (cardId: Int) -> Unit = {},
    onCardDeleted: () -> Unit = {},
    onBingoAchieved: () -> Unit = {},
    onTileClick: (index: Int) -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
    viewCardViewModel: ViewCardViewModel = koinInject(),
) {
    val scope = rememberCoroutineScope()
    val tileUploadState by viewCardViewModel.tileUploadState.collectAsState()
    val cardOwnerInfo by viewCardViewModel.cardOwnerInfo.collectAsState()
    val tiles by viewCardViewModel.tiles.collectAsState()
    val loadError by viewCardViewModel.loadError.collectAsState()
    val completedIndices by viewCardViewModel.completedIndices.collectAsState()
    val isCardComplete by viewCardViewModel.isCardComplete.collectAsState()
    val isCardVerified by viewCardViewModel.isCardVerified.collectAsState()
    val appConfig by viewCardViewModel.appConfig.collectAsState()

    LaunchedEffect(viewCardViewModel) {
        viewCardViewModel.events.collect { event ->
            when (event) {
                is ViewCardViewModel.ViewCardUiEvent.CardStarted -> onCardStarted(event.cardId)
                is ViewCardViewModel.ViewCardUiEvent.ErrorMessage ->
                    if (!viewCardViewModel.isTileDialogOpen) snackbarHostState.showSnackbar(event.message)

                is ViewCardViewModel.ViewCardUiEvent.BingoAchieved -> onBingoAchieved()
                is ViewCardViewModel.ViewCardUiEvent.CardDeleted -> onCardDeleted()
            }
        }
    }

    LaunchedEffect(mode) { viewCardViewModel.load(mode) }

    ViewCardBody(
        mode = mode,
        tiles = tiles,
        loadError = loadError,
        completedIndices = completedIndices,
        tileUploadState = tileUploadState,
        cardOwnerInfo = cardOwnerInfo,
        isCardComplete = isCardComplete,
        isCardVerified = isCardVerified,
        showTileIcons = appConfig.showTileIcons,
        onTileClick = onTileClick,
        onTileBounds = { index, bounds -> viewCardViewModel.tileBounds[index] = bounds },
        onDeleteCard = {
            if (mode is ViewCardMode.ViewOwn) scope.launch { viewCardViewModel.deleteCard(mode.cardId) }
        },
        modifier = modifier,
    )
}

@Composable
fun ViewCardBody(
    mode: ViewCardMode,
    tiles: List<CardTile>?,
    modifier: Modifier = Modifier,
    loadError: Boolean = false,
    completedIndices: Set<Int> = emptySet(),
    tileUploadState: Map<Int, ViewCardViewModel.TileUploadState> = emptyMap(),
    cardOwnerInfo: CardOwnerInfo? = null,
    isCardComplete: Boolean = false,
    isCardVerified: Boolean = false,
    showTileIcons: Boolean = false,
    onTileClick: (index: Int) -> Unit = {},
    onTileBounds: (index: Int, bounds: Rect) -> Unit = { _, _ -> },
    onDeleteCard: () -> Unit = {},
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Card") },
            text = { Text("Are you sure you want to delete this card? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDeleteCard()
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

    Box(modifier = modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        if (loadError) {
            Box(Modifier.padding(32.dp)) {
                Text("Error loading data...")
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 12.dp)) {
                if (mode !is ViewCardMode.Create) {
                    if (cardOwnerInfo != null) {
                        BingoCardNameplate(
                            ownerInfo = cardOwnerInfo,
                            isComplete = isCardComplete,
                            isVerified = isCardVerified,
                        )
                    } else {
                        BingoCardNameplateShimmer()
                    }
                }
                CardTileGrid(
                    tiles = tiles,
                    showIcon = showTileIcons,
                    selectedIndices = completedIndices,
                    tileUploadState = tileUploadState,
                    onTileClick = onTileClick,
                    onTileBounds = onTileBounds,
                )
                if (tiles == null && mode !is ViewCardMode.ViewOther) {
                    TextLineShimmer(
                        width = 200.dp,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 15.dp, bottom = 5.dp),
                    )
                }
                if (tiles != null && mode !is ViewCardMode.ViewOther) {
                    Text(
                        text = if (mode is ViewCardMode.Create) "Tap a tile to start playing!" else "Tap a tile to mark it or add a photo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier =
                            Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 15.dp, bottom = 5.dp),
                    )
                }
                if (mode is ViewCardMode.ViewOwn && tiles == null) {
                    // Same 48dp as the Delete card button's touch target, so the card doesn't jump when it loads.
                    Box(
                        modifier = Modifier.align(Alignment.CenterHorizontally).height(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        TextLineShimmer(width = 72.dp)
                    }
                }
                if (mode is ViewCardMode.ViewOwn && tiles != null) {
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
}

@Composable
fun CardTileGrid(
    tiles: List<CardTile>?,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
    selectedIndices: Set<Int> = emptySet(),
    tileUploadState: Map<Int, ViewCardViewModel.TileUploadState> = emptyMap(),
    onTileClick: (index: Int) -> Unit = {},
    onTileBounds: (index: Int, bounds: Rect) -> Unit = { _, _ -> },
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
                                modifier = Modifier.onGloballyPositioned { onTileBounds(index, it.boundsInWindow()) },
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
fun TextLineShimmer(
    width: Dp,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "text-shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "text-shimmer-alpha",
    )
    Box(
        modifier =
            modifier
                .width(width)
                .height(14.dp)
                .background(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    shape = MaterialTheme.shapes.small,
                ),
    )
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

@Composable
fun CardTileItem(
    tile: CardTile,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    showIcon: Boolean = true,
    uploadState: ViewCardViewModel.TileUploadState? = null,
    onClick: () -> Unit = {},
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val hasPhoto = uploadState is ViewCardViewModel.TileUploadState.Done

    Box(modifier = modifier.aspectRatio(if (showIcon) 3f / 5f else 1f)) {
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
                        .clickable(onClick = onClick),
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
                            .clickable(onClick = onClick),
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
}

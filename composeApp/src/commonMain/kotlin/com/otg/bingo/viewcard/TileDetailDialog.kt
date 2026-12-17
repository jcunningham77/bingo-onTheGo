package com.otg.bingo.viewcard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.otg.bingo.icons.toIcon
import com.otg.bingo.icons.toPainter
import com.otg.bingo.media.MediaSource
import com.otg.bingo.media.rememberMediaPicker
import com.otg.bingo.model.CardTile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

val TileDetailDialogProperties =
    DialogProperties(
        usePlatformDefaultWidth = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
    )

private const val CONFIRM_WINDOW_MS = 3000L
private const val CELEBRATION_MS = 650L

// Wires the tile dialog to the open card's ViewModel; its window comes from Nav3's DialogSceneStrategy.
@Composable
fun TileDetailDialogContent(
    mode: ViewCardMode,
    tileIndex: Int,
    onClose: () -> Unit,
    viewCardViewModel: ViewCardViewModel = koinInject(),
) {
    val tiles by viewCardViewModel.tiles.collectAsState()
    val completedIndices by viewCardViewModel.completedIndices.collectAsState()
    val tileUploadState by viewCardViewModel.tileUploadState.collectAsState()
    val tile = tiles?.getOrNull(tileIndex)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var confirmArmed by remember { mutableStateOf(false) }
    var celebrating by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val progress = remember { Animatable(0f) }
    val fromBounds = remember { viewCardViewModel.tileBounds[tileIndex] }
    var finalBounds by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
    }
    LaunchedEffect(confirmArmed) {
        if (confirmArmed) {
            delay(CONFIRM_WINDOW_MS)
            confirmArmed = false
        }
    }
    DisposableEffect(viewCardViewModel) {
        viewCardViewModel.isTileDialogOpen = true
        onDispose { viewCardViewModel.isTileDialogOpen = false }
    }
    LaunchedEffect(viewCardViewModel) {
        viewCardViewModel.events
            .filterIsInstance<ViewCardViewModel.ViewCardUiEvent.ErrorMessage>()
            .collect { errorMessage = it.message }
    }

    fun dismiss() {
        if (closing) return
        closing = true
        scope.launch {
            progress.animateTo(0f, tween(220))
            onClose()
        }
    }

    val mediaPicker =
        rememberMediaPicker { bytes ->
            if (bytes != null) {
                errorMessage = null
                scope.launch { viewCardViewModel.uploadTileMedia(mode, tileIndex, bytes) }
            }
        }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { dismiss() },
        contentAlignment = Alignment.Center,
    ) {
        if (tile == null) return@Box
        TileDetailContent(
            tile = tile,
            isCompleted = tileIndex in completedIndices,
            uploadState = tileUploadState[tileIndex],
            canEdit = mode !is ViewCardMode.ViewOther,
            confirmArmed = confirmArmed,
            celebrating = celebrating,
            busy = busy,
            errorMessage = errorMessage,
            onMarkComplete = {
                if (!busy) {
                    busy = true
                    errorMessage = null
                    celebrating = true
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    scope.launch {
                        val landed = viewCardViewModel.markTileComplete(mode, tileIndex, completed = true)
                        if (landed) {
                            delay(CELEBRATION_MS)
                            dismiss()
                        } else {
                            celebrating = false
                            busy = false
                        }
                    }
                }
            },
            onMarkIncomplete = {
                if (!confirmArmed) {
                    confirmArmed = true
                } else if (!busy) {
                    confirmArmed = false
                    busy = true
                    errorMessage = null
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOff)
                    scope.launch {
                        viewCardViewModel.markTileComplete(mode, tileIndex, completed = false)
                        busy = false
                    }
                }
            },
            onTakePhoto = { mediaPicker.launch(MediaSource.CAMERA) },
            onChoosePhoto = { mediaPicker.launch(MediaSource.GALLERY) },
            onClose = ::dismiss,
            modifier =
                Modifier
                    .onGloballyPositioned { finalBounds = it.boundsInWindow() }
                    .graphicsLayer {
                        val p = progress.value
                        val from = fromBounds
                        val to = finalBounds
                        alpha = (p * 2f).coerceIn(0f, 1f)
                        if (from != null && to != null && to.width > 0f && to.height > 0f) {
                            scaleX = lerp(from.width / to.width, 1f, p)
                            scaleY = lerp(from.height / to.height, 1f, p)
                            translationX = lerp(from.center.x - to.center.x, 0f, p)
                            translationY = lerp(from.center.y - to.center.y, 0f, p)
                        } else {
                            scaleX = lerp(0.8f, 1f, p)
                            scaleY = lerp(0.8f, 1f, p)
                        }
                    }
                    // Taps inside the dialog must not reach the dismissing backdrop.
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        )
    }
}

@Composable
fun TileDetailContent(
    tile: CardTile,
    isCompleted: Boolean,
    uploadState: ViewCardViewModel.TileUploadState?,
    canEdit: Boolean,
    modifier: Modifier = Modifier,
    confirmArmed: Boolean = false,
    celebrating: Boolean = false,
    busy: Boolean = false,
    errorMessage: String? = null,
    onMarkComplete: () -> Unit = {},
    onMarkIncomplete: () -> Unit = {},
    onTakePhoto: () -> Unit = {},
    onChoosePhoto: () -> Unit = {},
    onClose: () -> Unit = {},
) {
    val checkScale by animateFloatAsState(
        targetValue = if (celebrating) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tile-check",
    )
    Surface(
        modifier = modifier.width(300.dp),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
    ) {
        Box {
            Column(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (isCompleted) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (uploadState) {
                        is ViewCardViewModel.TileUploadState.Done ->
                            AsyncImage(
                                model = uploadState.publicUrl,
                                contentDescription = "Photo proof",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        is ViewCardViewModel.TileUploadState.Loading -> CircularProgressIndicator()
                        null ->
                            Icon(
                                painter = tile.toIcon().toPainter(),
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                                tint =
                                    if (isCompleted) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                            )
                    }
                    if (checkScale > 0f) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier =
                                Modifier
                                    .size(96.dp)
                                    .graphicsLayer {
                                        scaleX = checkScale
                                        scaleY = checkScale
                                    },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = tile.tileName,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                if (isCompleted) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (canEdit) {
                    Spacer(Modifier.height(16.dp))
                    if (!isCompleted) {
                        Button(
                            onClick = onMarkComplete,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Mark complete")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(onClick = onTakePhoto, enabled = !busy, modifier = Modifier.weight(1f)) {
                            Text("Camera")
                        }
                        OutlinedButton(onClick = onChoosePhoto, enabled = !busy, modifier = Modifier.weight(1f)) {
                            Text("Gallery")
                        }
                    }
                    if (isCompleted) {
                        TextButton(
                            onClick = onMarkIncomplete,
                            enabled = !busy,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Text(if (confirmArmed) "Tap again to confirm" else "Mark incomplete")
                        }
                    }
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
            }
        }
    }
}

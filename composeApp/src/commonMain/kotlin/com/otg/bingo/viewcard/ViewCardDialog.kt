package com.otg.bingo.viewcard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.koin.compose.koinInject

val ViewCardDialogProperties =
    DialogProperties(
        usePlatformDefaultWidth = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = false,
    )

@Composable
fun ViewCardDialog(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: (cardId: Int) -> Unit = {},
    onCardDeleted: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
) {
    Dialog(onDismissRequest = onClose, properties = ViewCardDialogProperties) {
        ViewCardDialogContent(mode, onClose, onCreateCardSuccess, onCardDeleted, onNavigateToLeaderboard)
    }
}

// The dialog body without its window, for hosts that supply their own (e.g. Nav3's DialogSceneStrategy).
@Composable
fun ViewCardDialogContent(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: (cardId: Int) -> Unit = {},
    onCardDeleted: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val viewCardViewModel = koinInject<ViewCardViewModel>()
    val gameThemeName by viewCardViewModel.gameThemeName.collectAsState()
    val appConfig by viewCardViewModel.appConfig.collectAsState()
    var showBingoCelebration by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier =
                Modifier
                    .fillMaxHeight(if (appConfig.showTileIcons) 0.9f else 0.75f)
                    .width(340.dp)
                    .padding(horizontal = 10.dp)
                    .align(Alignment.Center),
            shape = MaterialTheme.shapes.large,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ViewCardContent(
                    mode,
                    onClose,
                    onCreateCardSuccess,
                    onCardDeleted,
                    onBingoAchieved = { showBingoCelebration = true },
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.padding(top = 48.dp),
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart)
                            .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.width(48.dp))
                    Text(
                        text = gameThemeName ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                        )
                    }
                }
                if (showBingoCelebration) {
                    BingoCelebrationOverlay(
                        onNavigateToLeaderboard = {
                            showBingoCelebration = false
                            onNavigateToLeaderboard()
                        },
                        onDismiss = { showBingoCelebration = false },
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

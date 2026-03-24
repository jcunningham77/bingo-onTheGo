package com.otg.bingo.viewcard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun ViewCardDialog(
    mode: ViewCardMode,
    onClose: () -> Unit,
    onCreateCardSuccess: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Dialog(
        onDismissRequest = onClose,
        properties =
            DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
            ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier =
                    Modifier
                        .height(500.dp)
                        .width(340.dp)
                        .padding(horizontal = 10.dp)
                        .align(Alignment.Center),
                shape = MaterialTheme.shapes.large,
            ) {
                ViewCardContent(mode, onClose, onCreateCardSuccess, snackbarHostState = snackbarHostState)
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

package com.otg.bingo.cards

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.otg.bingo.di.LocalAppComponent
import com.otg.bingo.model.Card
import com.otg.bingo.viewcard.ViewCardDialog
import com.otg.bingo.viewcard.ViewCardMode
import com.otg.bingo.views.UiState
import com.otg.bingo.views.toUIState

@Composable
fun ViewCardsDialog(
    mode: ViewCardsMode,
    onClose: () -> Unit,
    viewCardsViewModel: ViewCardsViewModel = LocalAppComponent.current.viewCardsViewModel,
) {
    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }
    var viewingCardId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(mode) {
        viewCardsViewModel.cards(mode).collect { result ->
            uiState = result.toUIState()
        }
    }

    viewingCardId?.let { cardId ->
        val cardMode =
            if (mode is ViewCardsMode.ViewOther) {
                ViewCardMode.ViewOther(cardId)
            } else {
                ViewCardMode.ViewOwn(cardId)
            }
        ViewCardDialog(
            mode = cardMode,
            onClose = { viewingCardId = null },
        )
    }

    Dialog(
        onDismissRequest = onClose,
        properties =
            DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
            ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth(0.92f)
                        .heightIn(min = 300.dp, max = 600.dp)
                        .align(Alignment.Center),
                shape = MaterialTheme.shapes.large,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ViewCardsContent(
                        mode = mode,
                        uiState = uiState,
                        onCardClick = { card: Card -> viewingCardId = card.id },
                        modifier = Modifier.padding(top = 48.dp),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                        )
                    }
                }
            }
        }
    }
}

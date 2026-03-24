package com.otg.bingo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.otg.bingo.IosApp
import com.otg.bingo.IosAuthState

@Composable
actual fun SystemBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // TODO implement iOS specific logic
}

@Composable
actual fun NavigateToSignIn() {
    SideEffect {
        IosApp.authState.value = IosAuthState.SignedOut
    }
}

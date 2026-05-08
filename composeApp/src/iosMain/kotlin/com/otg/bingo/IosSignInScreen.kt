package com.otg.bingo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.auth.AppleSignInButton
import com.otg.bingo.auth.EmailSignInButton
import com.otg.bingo.auth.EmailSignInScreen
import com.otg.bingo.auth.FacebookSignInButton
import com.otg.bingo.auth.SignInButtonSpacer
import com.otg.bingo.auth.SignInScreenLayout

@Composable
fun IosSignInScreen(
    onAppleSignInRequested: () -> Unit,
    onGoogleSignInRequested: () -> Unit,
    onFacebookSignInRequested: () -> Unit,
) {
    var showEmailSignIn by remember { mutableStateOf(false) }

    if (showEmailSignIn) {
        EmailSignInScreen(
            onSuccess = { IosApp.authState.value = IosAuthState.SignedIn },
            onBack = { showEmailSignIn = false },
        )
        return
    }

    SignInScreenLayout {
        AppleSignInButton(
            modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
            onClick = onAppleSignInRequested,
        )
        SignInButtonSpacer()
        FacebookSignInButton(
            modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
            onClick = onFacebookSignInRequested,
        )
        SignInButtonSpacer()
        EmailSignInButton(
            modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
            onClick = { showEmailSignIn = true },
        )
    }
}

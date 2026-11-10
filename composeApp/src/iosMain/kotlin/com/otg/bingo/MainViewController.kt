package com.otg.bingo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.otg.bingo.di.initKoin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import platform.Foundation.NSLog
import platform.UIKit.UIViewController

@Suppress("ktlint:standard:function-naming")
fun MainViewController(
    onAppleSignInRequested: () -> Unit,
    onGoogleSignInRequested: () -> Unit,
    onFacebookSignInRequested: () -> Unit,
): UIViewController =
    ComposeUIViewController {
        val authState by IosApp.authState.collectAsState()
        when (authState) {
            IosAuthState.Loading -> {
                Box(Modifier.fillMaxSize()) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }

            IosAuthState.SignedIn -> App()

            IosAuthState.SignedOut ->
                IosSignInScreen(
                    onAppleSignInRequested = onAppleSignInRequested,
                    onGoogleSignInRequested = onGoogleSignInRequested,
                    onFacebookSignInRequested = onFacebookSignInRequested,
                )
        }
    }

fun initializeSession() {
    initKoin()
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val restored = IosApp.authRepository.tryRestoreSession()
            IosApp.authState.value = if (restored) IosAuthState.SignedIn else IosAuthState.SignedOut
        } catch (e: Exception) {
            NSLog("initializeSession failed: $e")
            IosApp.crashReporter.recordException(e)
            IosApp.authState.value = IosAuthState.SignedOut
        }
    }
}

fun signInWithApple(idToken: String) {
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val result =
                IosApp.authRepository.signIn(
                    com.otg.bingo.repository.internal.OAuthData(
                        token = idToken,
                        provider = com.otg.bingo.repository.internal.OauthProvider.APPLE,
                    ),
                )
            IosApp.authState.value = if (result.isSuccess) IosAuthState.SignedIn else IosAuthState.SignedOut
        } catch (e: Exception) {
            NSLog("signInWithApple failed: $e")
            IosApp.crashReporter.recordException(e)
            IosApp.authState.value = IosAuthState.SignedOut
        }
    }
}

fun signInWithAppleFailed() {
    IosApp.authState.value = IosAuthState.SignedOut
}

fun signInWithFacebookOAuthCallback(
    accessToken: String,
    refreshToken: String?,
    expiresIn: Long,
) {
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val result =
                IosApp.authRepository.signInWithOAuthCallback(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresIn = expiresIn,
                )
            IosApp.authState.value = if (result.isSuccess) IosAuthState.SignedIn else IosAuthState.SignedOut
        } catch (e: Exception) {
            NSLog("signInWithFacebookOAuthCallback failed: $e")
            IosApp.crashReporter.recordException(e)
            IosApp.authState.value = IosAuthState.SignedOut
        }
    }
}

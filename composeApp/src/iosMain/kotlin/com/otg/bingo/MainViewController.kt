package com.otg.bingo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import com.otg.bingo.auth.AppleSignInButton
import com.otg.bingo.auth.EmailSignInButton
import com.otg.bingo.auth.FacebookSignInButton
import com.otg.bingo.auth.SignInButtonSpacer
import com.otg.bingo.di.initKoin
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.repository.internal.OauthProvider
import platform.UIKit.UIViewController

// onGoogleSignInRequested stays in the signature for ContentView.swift; Google sign-in isn't wired on iOS yet.
@Suppress("ktlint:standard:function-naming", "UNUSED_PARAMETER")
fun MainViewController(
    onAppleSignInRequested: () -> Unit,
    onGoogleSignInRequested: () -> Unit,
    onFacebookSignInRequested: () -> Unit,
): UIViewController =
    ComposeUIViewController {
        App(
            signInButtons = { onEmailSignIn ->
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
                    onClick = onEmailSignIn,
                )
            },
        )
    }

fun initializeSession() {
    initKoin()
    IosApp.sessionNavigator.restoreSession()
}

fun signInWithApple(idToken: String) {
    IosApp.sessionNavigator.signIn(OAuthData(token = idToken, provider = OauthProvider.APPLE))
}

fun signInWithAppleFailed() {
    IosApp.sessionNavigator.onSignedOut()
}

fun signInWithFacebookOAuthCallback(
    accessToken: String,
    refreshToken: String?,
    expiresIn: Long,
) {
    IosApp.sessionNavigator.signInWithOAuthCallback(accessToken, refreshToken, expiresIn)
}

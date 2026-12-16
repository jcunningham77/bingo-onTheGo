package com.otg.bingo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.auth.EmailSignInButton
import com.otg.bingo.auth.FacebookOAuthAndroid
import com.otg.bingo.auth.FacebookSignInButton
import com.otg.bingo.auth.GoogleIdTokenAndroid
import com.otg.bingo.auth.GoogleSignInButton
import com.otg.bingo.auth.SignInButtonSpacer
import com.otg.bingo.nav.SessionNavigator
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.repository.internal.OauthProvider
import com.otg.bingo.util.loggi
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MainActivity :
    ComponentActivity(),
    KoinComponent {
    private val webClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID
    private val sessionNavigator: SessionNavigator by inject()
    private val crashReporter: CrashReporter by inject()

    private val googleIdToken by lazy { GoogleIdTokenAndroid(this, webClientId) }
    private val facebookOAuth by lazy { FacebookOAuthAndroid(this) }

    private val oneTapLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            val googleOAuthResult = googleIdToken.extractOauthAccountData(result.data)
            val idToken = googleOAuthResult.idToken ?: return@registerForActivityResult
            loggi(" onTapLauncher - received googleOAuthResult from sign in: $googleOAuthResult")
            sessionNavigator.signIn(OAuthData(idToken, OauthProvider.GOOGLE))
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        val splashScreen = installSplashScreen()

        var keepSplashOnScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }

        Handler(Looper.getMainLooper()).postDelayed({
            keepSplashOnScreen = false
        }, 2000)
        super.onCreate(savedInstanceState)
        actionBar?.hide()

        sessionNavigator.restoreSession()
        setContent {
            App(
                signInButtons = { onEmailSignIn ->
                    GoogleSignInButton(
                        modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
                        onClick = ::beginGoogleSignIn,
                    )
                    SignInButtonSpacer()
                    FacebookSignInButton(
                        modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
                        onClick = ::beginFacebookSignIn,
                    )
                    SignInButtonSpacer()
                    EmailSignInButton(
                        modifier = Modifier.height(48.dp).fillMaxWidth(.80f),
                        onClick = onEmailSignIn,
                    )
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val uri = intent.data ?: return
        if (uri.scheme == "com.otg.bingo" && uri.host == "oauth") {
            handleOAuthCallback(uri)
        }
    }

    private fun beginGoogleSignIn() {
        try {
            googleIdToken.beginSignIn(
                launcher = oneTapLauncher,
                onError = { error -> loggi(" google sign in error: $error") },
            )
        } catch (throwable: Throwable) {
            loggi(" google beginSignIn threw: $throwable")
            crashReporter.recordException(throwable)
        }
    }

    private fun beginFacebookSignIn() {
        try {
            facebookOAuth.beginSignIn()
        } catch (throwable: Throwable) {
            loggi(" facebook beginSignIn threw: $throwable")
            crashReporter.recordException(throwable)
        }
    }

    private fun handleOAuthCallback(uri: Uri) {
        loggi("handle handleOAuthCallback $uri")
        val params =
            uri.fragment
                ?.split("&")
                ?.mapNotNull {
                    val parts = it.split("=", limit = 2)
                    if (parts.size == 2) parts[0] to parts[1] else null
                }?.toMap()
                .orEmpty()

        val accessToken =
            params["access_token"] ?: run {
                loggi("OAuth callback missing access_token")
                sessionNavigator.onSignedOut()
                return
            }
        val refreshToken = params["refresh_token"]
        val expiresIn = params["expires_in"]?.toLongOrNull() ?: 3600L

        loggi("OAuth callback received, exchanging tokens")
        sessionNavigator.signInWithOAuthCallback(accessToken, refreshToken, expiresIn)
    }
}

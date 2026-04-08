package com.otg.bingo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.otg.bingo.auth.EmailSignInScreen
import com.otg.bingo.auth.FacebookOAuthAndroid
import com.otg.bingo.auth.GoogleIdTokenAndroid
import com.otg.bingo.navigation.BrandingTopBar
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.repository.internal.OauthProvider
import com.otg.bingo.util.loggi
import kotlinx.coroutines.launch
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.facebook_icon
import org.jetbrains.compose.resources.painterResource as cmpPainterResource

class MainActivity : ComponentActivity() {
    private val webClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID

    private val googleIdToken by lazy { GoogleIdTokenAndroid(this, webClientId) }
    private val facebookOAuth by lazy { FacebookOAuthAndroid(this) }

    private val oneTapLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            val googleOAuthResult = googleIdToken.extractOauthAccountData(result.data)
            val idToken = googleOAuthResult.idToken ?: return@registerForActivityResult
            loggi(" onTapLauncher - received googleOAuthResult from sign in: $googleOAuthResult")
            showLoading()
            lifecycleScope.launch {
                try {
                    val authRepository = (application as AndroidApp).appComponent.authRepository
                    val authResult = authRepository.signIn(OAuthData(idToken, OauthProvider.GOOGLE))
                    if (authResult.isSuccess) {
                        setContent { App((application as AndroidApp).appComponent) }
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Error signing in: ${authResult.exceptionOrNull()?.message}",
                            Toast.LENGTH_SHORT,
                        )
                        showSignInScreen()
                    }
                } catch (throwable: Throwable) {
                    loggi(" error signing in w supabase: $throwable")
                }
            }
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

        lifecycleScope.launch {
            if ((application as AndroidApp).appComponent.authRepository.tryRestoreSession()) {
                loggi(" tryRestoreSession worked, forwarding to app.kt")
                setContent { App((application as AndroidApp).appComponent) }
            } else {
                showSignInScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val uri = intent.data ?: return
        if (uri.scheme == "com.otg.bingo" && uri.host == "oauth") {
            handleOAuthCallback(uri)
        }
    }

    private fun handleOAuthCallback(uri: Uri) {
        loggi("handle handleOAuthCallback $uri")
        val fragment =
            uri.fragment ?: run {
                loggi("OAuth callback missing fragment")
                showSignInScreen()
                return
            }
        val params =
            fragment
                .split("&")
                .mapNotNull {
                    val parts = it.split("=", limit = 2)
                    if (parts.size == 2) parts[0] to parts[1] else null
                }.toMap()

        val accessToken =
            params["access_token"] ?: run {
                loggi("OAuth callback missing access_token")
                showSignInScreen()
                return
            }
        val refreshToken = params["refresh_token"]
        val expiresIn = params["expires_in"]?.toLongOrNull() ?: 3600L

        loggi("OAuth callback received, exchanging tokens")
        showLoading()
        lifecycleScope.launch {
            val result =
                (application as AndroidApp)
                    .appComponent.authRepository
                    .signInWithOAuthCallback(accessToken, refreshToken, expiresIn)
            if (result.isSuccess) {
                setContent { App((application as AndroidApp).appComponent) }
            } else {
                loggi("signInWithOAuthCallback failed: ${result.exceptionOrNull()}")
                showSignInScreen()
            }
        }
    }

    private fun showLoading() {
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
        }
    }

    fun showSignInScreen() {
        setContent {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = { BrandingTopBar() },
            ) { paddingValues ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GoogleSignInButton(
                        modifier =
                            Modifier
                                .height(40.dp)
                                .fillMaxWidth(.80f),
                        onClick = {
                            googleIdToken.beginSignIn(
                                launcher = oneTapLauncher,
                                onError = { error -> loggi(" google sign in error: $error") },
                            )
                        },
                    )
                    Spacer(Modifier.height(16.dp))
                    FacebookSignInButton(
                        modifier =
                            Modifier
                                .height(40.dp)
                                .fillMaxWidth(.80f),
                        onClick = { facebookOAuth.beginSignIn() },
                    )
                    Spacer(Modifier.height(16.dp))
                    EmailSignInButton(
                        modifier =
                            Modifier
                                .height(40.dp)
                                .fillMaxWidth(.80f),
                        onClick = { showEmailSignInScreen() },
                    )
                }
            }
        }
    }

    private fun showEmailSignInScreen() {
        setContent {
            EmailSignInScreen(
                onSuccess = { setContent { App((application as AndroidApp).appComponent) } },
                onBack = { showSignInScreen() },
                (application as AndroidApp).appComponent.authRepository,
            )
        }
    }

    // TODO which of the below can be pushed up to composeApp package and reused from iOS?

    @Preview
    @Composable
    private fun EmailSignInButton(
        modifier: Modifier = Modifier,
        onClick: () -> Unit = {},
    ) {
        Button(
            onClick = onClick,
            modifier = modifier,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
            shape = RoundedCornerShape(4.dp),
        ) {
            Icon(Icons.Default.Mail, null)
            Spacer(Modifier.width(6.dp))
            Text("Sign in with Email")
        }
    }

    @Preview
    @Composable
    private fun GoogleSignInButton(
        modifier: Modifier = Modifier,
        onClick: () -> Unit = {},
    ) {
        Button(
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(0.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F1F1F),
                ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(4.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.sign_in_w_google_light),
                contentDescription = "Google",
                tint = Color.Unspecified,
            )
        }
    }

    @Preview
    @Composable
    private fun FacebookSignInButton(
        modifier: Modifier = Modifier,
        onClick: () -> Unit = {},
    ) {
        Button(
            onClick = onClick,
            modifier = modifier,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4267b2),
                    contentColor = Color.White,
                ),
            shape = RoundedCornerShape(4.dp),
        ) {
            Icon(
                painter = cmpPainterResource(Res.drawable.facebook_icon),
                contentDescription = "Google",
                tint = Color.Unspecified,
            )
            Spacer(Modifier.width(6.dp))
            Text("Sign in with Facebook")
        }
    }
}

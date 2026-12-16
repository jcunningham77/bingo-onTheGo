package com.otg.bingo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.request.crossfade
import coil3.util.DebugLogger
import com.otg.bingo.auth.EmailSignInScreen
import com.otg.bingo.auth.SignInScreenLayout
import com.otg.bingo.nav.AuthRoute
import com.otg.bingo.nav.MainGraph
import com.otg.bingo.nav.Route
import com.otg.bingo.nav.SessionNavigator
import com.otg.bingo.theme.BingoTheme
import org.koin.compose.koinInject

// Shared root for both platforms; only the sign-in provider buttons are platform-specific.
@Composable
fun App(
    signInButtons: @Composable ColumnScope.(onEmailSignIn: () -> Unit) -> Unit,
    sessionNavigator: SessionNavigator = koinInject(),
) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader
            .Builder(context)
            .crossfade(true)
            .logger(DebugLogger())
            .build()
    }

    BingoTheme {
        if (sessionNavigator.isBusy || sessionNavigator.backStack.isEmpty()) {
            Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            return@BingoTheme
        }

        NavDisplay(
            backStack = sessionNavigator.backStack,
            onBack = { if (sessionNavigator.backStack.size > 1) sessionNavigator.backStack.removeLastOrNull() },
            entryProvider =
                entryProvider<Route> {
                    entry<AuthRoute.SignIn> {
                        SignInScreenLayout { signInButtons(sessionNavigator::showEmailSignIn) }
                    }
                    entry<AuthRoute.EmailSignIn> {
                        EmailSignInScreen(
                            onSuccess = sessionNavigator::onSignedIn,
                            onBack = { sessionNavigator.backStack.removeLastOrNull() },
                        )
                    }
                    entry<MainGraph> {
                        AppScaffold(onSignedOut = sessionNavigator::onSignedOut)
                    }
                },
        )
    }
}

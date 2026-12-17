package com.otg.bingo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.request.crossfade
import coil3.util.DebugLogger
import com.otg.bingo.auth.EmailSignInScreen
import com.otg.bingo.auth.SettingsScreen
import com.otg.bingo.auth.SignInScreenLayout
import com.otg.bingo.cards.ViewCardsDialogContent
import com.otg.bingo.cards.ViewCardsDialogProperties
import com.otg.bingo.cards.ViewCardsMode
import com.otg.bingo.nav.AppNavigator
import com.otg.bingo.nav.AuthRoute
import com.otg.bingo.nav.MainGraph
import com.otg.bingo.nav.Route
import com.otg.bingo.nav.SettingsRoute
import com.otg.bingo.nav.SubscriptionRoute
import com.otg.bingo.nav.TileDetailRoute
import com.otg.bingo.nav.ViewCardRoute
import com.otg.bingo.nav.ViewCardsRoute
import com.otg.bingo.subscription.SubscriptionScreen
import com.otg.bingo.theme.BingoTheme
import com.otg.bingo.viewcard.TileDetailDialogContent
import com.otg.bingo.viewcard.TileDetailDialogProperties
import com.otg.bingo.viewcard.ViewCardDialogContent
import com.otg.bingo.viewcard.ViewCardDialogProperties
import com.otg.bingo.viewcard.ViewCardMode
import org.koin.compose.koinInject

// Shared root for both platforms; only the sign-in provider buttons are platform-specific.
@Composable
fun App(
    signInButtons: @Composable ColumnScope.(onEmailSignIn: () -> Unit) -> Unit,
    navigator: AppNavigator = koinInject(),
) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader
            .Builder(context)
            .crossfade(true)
            .logger(DebugLogger())
            .build()
    }

    BingoTheme {
        if (navigator.isBusy || navigator.backStack.isEmpty()) {
            Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            return@BingoTheme
        }

        NavDisplay(
            backStack = navigator.backStack,
            onBack = navigator::pop,
            sceneStrategies = remember { listOf(DialogSceneStrategy()) },
            entryProvider =
                entryProvider<Route> {
                    entry<AuthRoute.SignIn> {
                        SignInScreenLayout { signInButtons { navigator.push(AuthRoute.EmailSignIn) } }
                    }
                    entry<AuthRoute.EmailSignIn> {
                        EmailSignInScreen(onSuccess = navigator::onSignedIn, onBack = navigator::pop)
                    }
                    entry<MainGraph> {
                        AppScaffold()
                    }
                    entry<SettingsRoute> {
                        SettingsScreen(
                            onClose = navigator::pop,
                            onSignedOut = navigator::onSignedOut,
                            onManageSubscription = { navigator.push(SubscriptionRoute) },
                        )
                    }
                    entry<SubscriptionRoute> {
                        SubscriptionScreen(onClose = navigator::pop)
                    }
                    entry<ViewCardRoute>(metadata = DialogSceneStrategy.dialog(ViewCardDialogProperties)) { route ->
                        ViewCardDialogContent(
                            mode = route.mode,
                            onClose = navigator::pop,
                            onCardStarted = { cardId -> navigator.replace(route, ViewCardRoute(ViewCardMode.ViewOwn(cardId))) },
                            onOpenCard = { cardId -> navigator.replace(route, ViewCardRoute(ViewCardMode.ViewOwn(cardId))) },
                            onCardDeleted = navigator::pop,
                            onTileClick = { index -> navigator.push(TileDetailRoute(route.mode, index)) },
                            onNavigateToLeaderboard = navigator::goToLeaderboard,
                        )
                    }
                    entry<TileDetailRoute>(metadata = DialogSceneStrategy.dialog(TileDetailDialogProperties)) { route ->
                        TileDetailDialogContent(mode = route.mode, tileIndex = route.tileIndex, onClose = navigator::pop)
                    }
                    entry<ViewCardsRoute>(metadata = DialogSceneStrategy.dialog(ViewCardsDialogProperties)) { route ->
                        ViewCardsDialogContent(
                            mode = route.mode,
                            onClose = navigator::pop,
                            onCardClick = { cardId ->
                                val cardMode =
                                    when (route.mode) {
                                        is ViewCardsMode.ViewOther -> ViewCardMode.ViewOther(cardId)
                                        ViewCardsMode.ViewOwn -> ViewCardMode.ViewOwn(cardId)
                                    }
                                navigator.push(ViewCardRoute(cardMode))
                            },
                        )
                    }
                },
        )
    }
}

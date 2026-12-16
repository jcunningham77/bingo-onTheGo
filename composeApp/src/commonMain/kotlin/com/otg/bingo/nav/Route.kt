package com.otg.bingo.nav

import androidx.navigation3.runtime.NavKey
import com.otg.bingo.viewcard.ViewCardMode
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey

@Serializable
sealed interface AuthRoute : Route {
    @Serializable
    data object SignIn : AuthRoute

    @Serializable
    data object EmailSignIn : AuthRoute
}

// Root-level entry that hosts AppScaffold, which renders the MainRoute tabs on its own nested back stack.
@Serializable
data object MainGraph : Route

@Serializable
data object SettingsRoute : Route

@Serializable
data object SubscriptionRoute : Route

// Rendered as a dialog over the previous entry (see DialogSceneStrategy in App.kt).
@Serializable
data class ViewCardRoute(
    val mode: ViewCardMode,
) : Route

@Serializable
sealed interface MainRoute : Route {
    @Serializable
    data object CreateCard : MainRoute

    @Serializable
    data object MyCards : MainRoute

    @Serializable
    data object Leaderboard : MainRoute
}

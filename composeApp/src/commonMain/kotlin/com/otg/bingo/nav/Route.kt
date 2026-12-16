package com.otg.bingo.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey

@Serializable
sealed interface MainRoute : Route {
    @Serializable
    data object CreateCard : MainRoute

    @Serializable
    data object MyCards : MainRoute

    @Serializable
    data object Leaderboard : MainRoute
}

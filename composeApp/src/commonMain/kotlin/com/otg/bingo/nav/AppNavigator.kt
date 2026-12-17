package com.otg.bingo.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.internal.OAuthData
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class AppNavigator(
    private val authRepository: AuthRepository,
    private val crashReporter: CrashReporter,
    private val analyticsLogger: AnalyticsLogger,
) {
    private val scope = MainScope()

    val backStack = mutableStateListOf<Route>()

    val tabBackStack = mutableStateListOf<MainRoute>(MainRoute.CreateCard)

    val currentTab: MainRoute
        get() = tabBackStack.first()

    var isBusy by mutableStateOf(true)
        private set

    init {
        // Lives here rather than in a composable so screens leaving composition can't be mistaken for an expired session.
        scope.launch {
            var hadUser = false
            authRepository.currentUser().collect { user ->
                if (user != null) {
                    hadUser = true
                } else if (hadUser) {
                    hadUser = false
                    if (backStack.firstOrNull() == MainGraph) onSignedOut()
                }
            }
        }
    }

    // Idempotent so Activity recreation (e.g. rotation) doesn't re-run restore over an established session.
    fun restoreSession() {
        if (backStack.isNotEmpty()) return
        runAuth { authRepository.tryRestoreSession() }
    }

    fun signIn(oAuthData: OAuthData) {
        runAuth { authRepository.signIn(oAuthData).isSuccess }
    }

    fun signInWithOAuthCallback(
        accessToken: String,
        refreshToken: String?,
        expiresIn: Long,
    ) {
        runAuth { authRepository.signInWithOAuthCallback(accessToken, refreshToken, expiresIn).isSuccess }
    }

    fun onSignedIn() {
        replaceStack(MainGraph)
    }

    fun onSignedOut() {
        tabBackStack.clear()
        tabBackStack.add(MainRoute.CreateCard)
        replaceStack(AuthRoute.SignIn)
    }

    fun push(route: Route) {
        backStack.add(route)
    }

    fun pop() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    fun replaceTop(route: Route) {
        if (backStack.size > 1) backStack[backStack.lastIndex] = route
    }

    // Swaps an entry in place, even one beneath the top (e.g. the card under an open tile dialog).
    fun replace(
        old: Route,
        new: Route,
    ) {
        val index = backStack.lastIndexOf(old)
        if (index > 0) backStack[index] = new
    }

    // Tabs replace the stack rather than push, so switching tabs never builds back history.
    fun selectTab(tab: MainRoute) {
        tabBackStack.clear()
        tabBackStack.add(tab)
        analyticsLogger.logEvent("screen_view", mapOf("screen_name" to tab::class.simpleName.orEmpty()))
    }

    fun goToLeaderboard() {
        while (backStack.lastOrNull() != MainGraph && backStack.size > 1) backStack.removeLastOrNull()
        selectTab(MainRoute.Leaderboard)
    }

    private fun replaceStack(route: Route) {
        backStack.clear()
        backStack.add(route)
        isBusy = false
    }

    private fun runAuth(attempt: suspend () -> Boolean) {
        scope.launch {
            isBusy = true
            val signedIn =
                try {
                    attempt()
                } catch (e: Exception) {
                    crashReporter.recordException(e)
                    false
                }
            if (signedIn) onSignedIn() else onSignedOut()
        }
    }
}

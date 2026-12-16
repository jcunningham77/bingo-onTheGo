package com.otg.bingo.nav

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.internal.OAuthData
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class SessionNavigator(
    private val authRepository: AuthRepository,
    private val crashReporter: CrashReporter,
) {
    private val scope = MainScope()

    val backStack = mutableStateListOf<Route>()

    var isBusy by mutableStateOf(true)
        private set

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

    fun showEmailSignIn() {
        backStack.add(AuthRoute.EmailSignIn)
    }

    fun onSignedIn() {
        replaceStack(MainGraph)
    }

    fun onSignedOut() {
        replaceStack(AuthRoute.SignIn)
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

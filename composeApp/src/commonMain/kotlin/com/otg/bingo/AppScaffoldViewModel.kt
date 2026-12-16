package com.otg.bingo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.model.UserProfile
import com.otg.bingo.nav.MainRoute
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.viewcard.ViewCardMode
import kotlinx.coroutines.flow.Flow

/**
 * Holds AppScaffold's navigation/dialog state. AppScaffoldViewModel is an
 * Application-scoped singleton (see the Koin module in di/AppModule.kt), so this state survives
 * Activity recreation (e.g. rotation) unlike plain `remember { mutableStateOf(...) }`
 * would inside the composable, which is torn down and rebuilt along with it.
 */
class AppScaffoldViewModel(
    val authRepository: AuthRepository,
    private val analyticsLogger: AnalyticsLogger,
) {
    fun userProfile(): Flow<UserProfile?> = authRepository.currentUser()

    val backStack = mutableStateListOf<MainRoute>(MainRoute.CreateCard)

    val currentTab: MainRoute
        get() = backStack.last()

    // Tabs replace the stack rather than push, so switching tabs never builds back history.
    fun selectTab(tab: MainRoute) {
        backStack.clear()
        backStack.add(tab)
        analyticsLogger.logEvent("screen_view", mapOf("screen_name" to tab::class.simpleName.orEmpty()))
    }

    var activeDialogMode: ViewCardMode? by mutableStateOf(null)
    var profileAvatarClicked: Int? by mutableStateOf(null)
    var hasSeenSignedInUser: Boolean by mutableStateOf(false)
    var showSubscriptionScreen: Boolean by mutableStateOf(false)

    // This is an app-lifetime singleton, so per-session state must be cleared explicitly on sign-out.
    fun resetSession() {
        activeDialogMode = null
        profileAvatarClicked = null
        hasSeenSignedInUser = false
        showSubscriptionScreen = false
        backStack.clear()
        backStack.add(MainRoute.CreateCard)
    }
}

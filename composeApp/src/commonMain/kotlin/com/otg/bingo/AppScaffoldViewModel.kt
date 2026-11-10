package com.otg.bingo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otg.bingo.model.UserProfile
import com.otg.bingo.nav.Screen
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
) {
    fun userProfile(): Flow<UserProfile?> = authRepository.currentUser()

    var currentScreen: Screen by mutableStateOf(Screen.CreateCard)
    var activeDialogMode: ViewCardMode? by mutableStateOf(null)
    var profileAvatarClicked: Int? by mutableStateOf(null)
    var signedOut: Boolean by mutableStateOf(false)
    var hasSeenSignedInUser: Boolean by mutableStateOf(false)
}

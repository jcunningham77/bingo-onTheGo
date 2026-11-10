package com.otg.bingo

import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object IosApp : KoinComponent {
    val authRepository: AuthRepository by inject()
    val crashReporter: CrashReporter by inject()
    val authState: MutableStateFlow<IosAuthState> = MutableStateFlow(IosAuthState.Loading)
}

enum class IosAuthState {
    Loading,
    SignedIn,
    SignedOut,
}

package com.otg.bingo

import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AppScaffoldViewModel(
    private val authRepository: AuthRepository,
) {
    fun userProfile(): Flow<UserProfile?> = authRepository.currentUser()
}

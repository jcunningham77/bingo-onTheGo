package com.otg.bingo.repository

import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.internal.OAuthData
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(oAuthData: OAuthData): Result<Unit>

    /** Called after a browser-based OAuth redirect (e.g. Facebook via Supabase). */
    suspend fun signInWithOAuthCallback(
        accessToken: String,
        refreshToken: String?,
        expiresIn: Long,
    ): Result<Unit>

    suspend fun tryRestoreSession(): Boolean

    suspend fun signOut(): Result<Unit>

    fun currentUser(): Flow<UserProfile?>
}

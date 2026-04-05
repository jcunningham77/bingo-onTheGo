package com.otg.bingo.repository

import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.internal.OAuthData
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(oAuthData: OAuthData): Result<Unit>

    suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<Unit>

    /**
     * Creates a new account. Returns success immediately if the user is signed in
     * (email confirmation disabled in Supabase), or throws an [EmailVerificationRequiredException]
     * if a confirmation email was sent instead.
     */
    suspend fun signUpWithEmail(
        email: String,
        password: String,
    ): Result<Unit>

    /** Called after a browser-based OAuth redirect (e.g. Facebook via Supabase). */
    suspend fun signInWithOAuthCallback(
        accessToken: String,
        refreshToken: String?,
        expiresIn: Long,
    ): Result<Unit>

    suspend fun tryRestoreSession(): Boolean

    suspend fun signOut(): Result<Unit>

    fun currentUser(): Flow<UserProfile?>

    /** Updates the cached avatar URL in-memory (and in persisted store) without a network round-trip. */
    suspend fun updateAvatarUrl(url: String)
}

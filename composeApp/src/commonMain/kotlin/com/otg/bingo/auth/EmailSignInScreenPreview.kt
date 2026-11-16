package com.otg.bingo.auth

import androidx.compose.runtime.Composable
import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.theme.BingoTheme
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.ui.tooling.preview.Preview

// EmailSignInScreen's `authRepository: AuthRepository = koinInject()` default would throw
// without a running Koin application, so previews pass this no-op fake explicitly instead.
private val previewAuthRepository =
    object : AuthRepository {
        override suspend fun signIn(oAuthData: OAuthData) = Result.success(Unit)

        override suspend fun signInWithEmail(
            email: String,
            password: String,
        ) = Result.success(Unit)

        override suspend fun signUpWithEmail(
            email: String,
            password: String,
        ) = Result.success(Unit)

        override suspend fun signInWithOAuthCallback(
            accessToken: String,
            refreshToken: String?,
            expiresIn: Long,
        ) = Result.success(Unit)

        override suspend fun tryRestoreSession() = false

        override suspend fun signOut() = Result.success(Unit)

        override fun currentUser() = flowOf<UserProfile?>(null)

        override suspend fun updateAvatarUrl(url: String) = Unit
    }

@Preview
@Composable
internal fun EmailSignInScreenPreview_Light() {
    BingoTheme(darkTheme = false) {
        EmailSignInScreen(onSuccess = {}, onBack = {}, authRepository = previewAuthRepository)
    }
}

@Preview
@Composable
internal fun EmailSignInScreenPreview_Dark() {
    BingoTheme(darkTheme = true) {
        EmailSignInScreen(onSuccess = {}, onBack = {}, authRepository = previewAuthRepository)
    }
}

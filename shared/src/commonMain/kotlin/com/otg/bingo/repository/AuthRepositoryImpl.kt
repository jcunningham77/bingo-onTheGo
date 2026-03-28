package com.otg.bingo.repository

import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.internal.AuthTokenStore
import com.otg.bingo.repository.internal.IdTokenGrantRequest
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.repository.internal.PersistedSession
import com.otg.bingo.repository.internal.RefreshTokenRequest
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.SupabaseSession
import com.otg.bingo.repository.internal.User
import com.otg.bingo.repository.internal.UserProfileStore
import com.otg.bingo.repository.internal.toPersistedSession
import com.otg.bingo.util.loggi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

class AuthRepositoryImpl(
    val httpClient: HttpClient,
    val authTokenStore: AuthTokenStore,
    val userProfileStore: UserProfileStore,
    scope: CoroutineScope,
) : AuthRepository {
    private val _currentUser = MutableStateFlow<UserProfile?>(null)

    init {
        scope.launch {
            _currentUser.value = userProfileStore.loadUserProfile()
        }
    }

    override suspend fun signIn(oAuthData: OAuthData): Result<Unit> {
        return runCatching {
            loggi("signInWithOauthToken = ${oAuthData.token}")
            val url = "${SUPABASE_HOST}/auth/v1/token?grant_type=id_token"

            val response =
                httpClient.post(url) {
                    contentType(ContentType.Application.Json)
                    setBody(
                        IdTokenGrantRequest(
                            provider = oAuthData.provider.apiValue,
                            idToken = oAuthData.token,
                        ),
                    )
                }

            if (response.status.isSuccess()) {
                val supabaseSession = response.body<SupabaseSession>()
                loggi("persisting user id as = ${supabaseSession.user.userId}")
                authTokenStore.saveSession(supabaseSession.toPersistedSession())
                val userProfile =
                    UserProfile(
                        supabaseSession.user.userMetadata.name,
                        supabaseSession.user.userMetadata.avatarUrl,
                        supabaseSession.user.userId,
                    )
                setCurrentUser(userProfile)
                return Result.success(Unit)
            } else {
                loggi(" error signing into Supabase ${response.status}")
                return Result.failure(Exception("error signing into Supabase ${response.status}"))
            }
        }.onFailure { throwable ->
            loggi("error signInWithOauthToken, exception: $throwable, message: ${throwable.message}")
        }
    }

    override suspend fun signInWithOAuthCallback(
        accessToken: String,
        refreshToken: String?,
        expiresIn: Long,
    ): Result<Unit> = runCatching {
        loggi("signInWithOAuthCallback")
        val userResponse = httpClient.get("$SUPABASE_HOST/auth/v1/user") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
        }
        if (!userResponse.status.isSuccess()) {
            throw Exception("failed to fetch user profile: ${userResponse.status}")
        }
        val user = userResponse.body<User>()
        authTokenStore.saveSession(
            PersistedSession(
                accessToken = accessToken,
                tokenType = "bearer",
                expiresInSeconds = expiresIn,
                refreshToken = refreshToken,
                obtainedAtEpochSeconds = Clock.System.now().epochSeconds,
                userId = user.userId,
            ),
        )
        val userProfile = UserProfile(user.userMetadata.name, user.userMetadata.avatarUrl, user.userId)
        setCurrentUser(userProfile)
    }.onFailure { throwable ->
        loggi("error signInWithOAuthCallback: $throwable")
    }

    override suspend fun tryRestoreSession(): Boolean {
        val session = authTokenStore.loadSession() ?: return false
        val now = Clock.System.now().epochSeconds
        val isExpired = now >= (session.obtainedAtEpochSeconds + session.expiresInSeconds)
        if (!isExpired) return true
        val refresh = session.refreshToken ?: return false
        return runCatching { signInWithRefreshToken(refresh) }.isSuccess
    }

    private suspend fun signInWithRefreshToken(refreshToken: String) {
        loggi("signInWithRefreshToken: $refreshToken")
        val url = "${SUPABASE_HOST}/auth/v1/token?grant_type=id_token"
        val response =
            httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(
                    RefreshTokenRequest(refreshToken = refreshToken),
                )
            }

        if (response.status.isSuccess()) {
            authTokenStore.saveSession(response.body<PersistedSession>())
        } else {
            throw Exception("refresh token failed")
        }
    }

    // TODO does this need to be suspend?
    private suspend fun setCurrentUser(userProfile: UserProfile) {
        loggi("setUser: $userProfile")
        userProfileStore.setUserProfile(userProfile)
        _currentUser.value = userProfile
    }

    override fun currentUser(): Flow<UserProfile?> = _currentUser.asStateFlow()

    override suspend fun signOut(): Result<Unit> {
        loggi("sign out")
        _currentUser.value = null
        userProfileStore.setUserProfile(null)
        authTokenStore.clear()
        return Result.success(Unit)
    }
}

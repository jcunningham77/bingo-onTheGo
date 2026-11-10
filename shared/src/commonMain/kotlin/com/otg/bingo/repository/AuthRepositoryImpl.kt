package com.otg.bingo.repository

import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.model.UserProfile
import com.otg.bingo.repository.internal.AuthTokenStore
import com.otg.bingo.repository.internal.EmailPasswordRequest
import com.otg.bingo.repository.internal.IdTokenGrantRequest
import com.otg.bingo.repository.internal.OAuthData
import com.otg.bingo.repository.internal.PersistedSession
import com.otg.bingo.repository.internal.ProfileAvatarUrlPatchDto
import com.otg.bingo.repository.internal.RefreshTokenRequest
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.SignUpResponse
import com.otg.bingo.repository.internal.SupabaseSession
import com.otg.bingo.repository.internal.UpdateUserMetaRequest
import com.otg.bingo.repository.internal.User
import com.otg.bingo.repository.internal.UserProfileStore
import com.otg.bingo.repository.internal.toPersistedSession
import com.otg.bingo.util.loggi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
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
    val analyticsLogger: AnalyticsLogger,
    val crashReporter: CrashReporter,
    scope: CoroutineScope,
) : AuthRepository {
    @Suppress("ktlint:standard:backing-property-naming")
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
                        supabaseSession.user.userMetadata.customAvatarUrl
                            ?: supabaseSession.user.userMetadata.avatarUrl,
                        supabaseSession.user.userId,
                    )
                setCurrentUser(userProfile)
                analyticsLogger.logEvent("login", mapOf("method" to oAuthData.provider.name))
                return Result.success(Unit)
            } else {
                loggi(" error signing into Supabase ${response.status}")
                return Result.failure(Exception("error signing into Supabase ${response.status}"))
            }
        }.onFailure { throwable ->
            loggi("error signInWithOauthToken, exception: $throwable, message: ${throwable.message}")
            crashReporter.recordException(throwable)
        }
    }

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<Unit> =
        runCatching {
            loggi("signInWithEmail: $email")
            val response =
                httpClient.post("$SUPABASE_HOST/auth/v1/token?grant_type=password") {
                    contentType(ContentType.Application.Json)
                    setBody(EmailPasswordRequest(email, password))
                }
            if (!response.status.isSuccess()) {
                throw Exception("Sign in failed: ${response.status}")
            }
            val session = response.body<SupabaseSession>()
            authTokenStore.saveSession(session.toPersistedSession())
            setCurrentUser(
                UserProfile(
                    session.user.userMetadata.name,
                    session.user.userMetadata.customAvatarUrl ?: session.user.userMetadata.avatarUrl,
                    session.user.userId,
                ),
            )
            analyticsLogger.logEvent("login", mapOf("method" to "email"))
        }.onFailure {
            loggi("signInWithEmail error: $it")
            crashReporter.recordException(it)
        }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
    ): Result<Unit> =
        runCatching {
            loggi("signUpWithEmail: $email")
            val response =
                httpClient.post("$SUPABASE_HOST/auth/v1/signup") {
                    contentType(ContentType.Application.Json)
                    setBody(EmailPasswordRequest(email, password))
                }
            if (!response.status.isSuccess()) {
                throw Exception("Sign up failed: ${response.status}")
            }
            val signUpResponse = response.body<SignUpResponse>()
            val accessToken = signUpResponse.accessToken
            if (accessToken != null && signUpResponse.user != null) {
                // Email confirmation disabled — session returned immediately
                authTokenStore.saveSession(
                    PersistedSession(
                        accessToken = accessToken,
                        tokenType = signUpResponse.tokenType ?: "bearer",
                        expiresInSeconds = signUpResponse.expiresIn ?: 3600L,
                        refreshToken = signUpResponse.refreshToken,
                        obtainedAtEpochSeconds = Clock.System.now().epochSeconds,
                        userId = signUpResponse.user.userId,
                    ),
                )
                setCurrentUser(
                    UserProfile(
                        signUpResponse.user.userMetadata.name,
                        signUpResponse.user.userMetadata.customAvatarUrl
                            ?: signUpResponse.user.userMetadata.avatarUrl,
                        signUpResponse.user.userId,
                    ),
                )
                analyticsLogger.logEvent("sign_up", mapOf("method" to "email"))
            } else {
                // Confirmation email sent — surface a friendly message so the UI can display it
                throw EmailVerificationRequiredException(email)
            }
        }.onFailure {
            loggi("signUpWithEmail error: $it")
            if (it !is EmailVerificationRequiredException) crashReporter.recordException(it)
        }

    override suspend fun signInWithOAuthCallback(
        accessToken: String,
        refreshToken: String?,
        expiresIn: Long,
    ): Result<Unit> =
        runCatching {
            loggi("signInWithOAuthCallback")
            val userResponse =
                httpClient.get("$SUPABASE_HOST/auth/v1/user") {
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
            val userProfile =
                UserProfile(
                    user.userMetadata.name,
                    user.userMetadata.customAvatarUrl ?: user.userMetadata.avatarUrl,
                    user.userId,
                )
            setCurrentUser(userProfile)
            analyticsLogger.logEvent("login", mapOf("method" to "oauth_callback"))
        }.onFailure { throwable ->
            loggi("error signInWithOAuthCallback: $throwable")
            crashReporter.recordException(throwable)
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
        val url = "${SUPABASE_HOST}/auth/v1/token?grant_type=refresh_token"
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

    private suspend fun setCurrentUser(userProfile: UserProfile) {
        loggi("setUser: $userProfile")
        userProfileStore.setUserProfile(userProfile)
        _currentUser.value = userProfile
        crashReporter.setUserId(userProfile.userId)
    }

    override fun currentUser(): Flow<UserProfile?> = _currentUser.asStateFlow()

    override suspend fun updateAvatarUrl(url: String) {
        val userProfile = _currentUser.value ?: return

        // Update public.profiles.avatar_url (used when other users view this user's cards)
        val patchResponse =
            httpClient.patch("$SUPABASE_HOST/rest/v1/profiles?id=eq.${userProfile.userId}") {
                contentType(ContentType.Application.Json)
                setBody(ProfileAvatarUrlPatchDto(url))
            }
        if (!patchResponse.status.isSuccess()) {
            loggi("updateAvatarUrl profiles PATCH failed: ${patchResponse.status}")
            return
        }

        // Persist into auth.users.raw_user_meta_data so the next login auth response
        // returns the uploaded URL without requiring a separate round-trip to public.profiles.
        val metaResponse =
            httpClient.put("$SUPABASE_HOST/auth/v1/user") {
                contentType(ContentType.Application.Json)
                setBody(UpdateUserMetaRequest(data = mapOf("custom_avatar_url" to url)))
            }
        if (!metaResponse.status.isSuccess()) {
            // Non-fatal: public.profiles is already updated and local state is correct.
            // The uploaded avatar will be visible in this session; it will be re-read from
            // public.profiles on next login until the metadata is eventually consistent.
            loggi("updateAvatarUrl user metadata PUT failed: ${metaResponse.status}")
        }

        setCurrentUser(userProfile.copy(avatarUrl = url))
    }

    override suspend fun signOut(): Result<Unit> {
        loggi("sign out")
        _currentUser.value = null
        userProfileStore.setUserProfile(null)
        authTokenStore.clear()
        crashReporter.setUserId(null)
        return Result.success(Unit)
    }
}

package com.otg.bingo.di

import com.otg.bingo.AppScaffoldViewModel
import com.otg.bingo.auth.SettingsViewModel
import com.otg.bingo.cards.ViewCardsViewModel
import com.otg.bingo.createcard.gamethemes.GameThemesViewModel
import com.otg.bingo.leaderboard.LeaderboardViewModel
import com.otg.bingo.model.AppConfig
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.AuthRepositoryImpl
import com.otg.bingo.repository.BingoRepository
import com.otg.bingo.repository.BingoRepositoryImpl
import com.otg.bingo.repository.MediaRepository
import com.otg.bingo.repository.MediaRepositoryImpl
import com.otg.bingo.repository.RemoteConfigRepository
import com.otg.bingo.repository.RemoteConfigRepositoryImpl
import com.otg.bingo.repository.internal.AuthCallbackHolder
import com.otg.bingo.repository.internal.AuthTokenStore
import com.otg.bingo.repository.internal.AuthTokenStoreImpl
import com.otg.bingo.repository.internal.HttpClientFactory
import com.otg.bingo.repository.internal.SupabaseRealtimeClient
import com.otg.bingo.repository.internal.UserProfileStore
import com.otg.bingo.repository.internal.UserProfileStoreImpl
import com.otg.bingo.viewcard.ViewCardViewModel
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppComponentImpl : AppComponent {
    override val userProfileStore: UserProfileStore by lazy { UserProfileStoreImpl() }
    override val authTokenStore: AuthTokenStore by lazy { AuthTokenStoreImpl() }

    private val authCallbackHolder = AuthCallbackHolder()
    private val httpClient: HttpClient = HttpClientFactory.build(authTokenStore, authCallbackHolder)
    private val webSocketHttpClient: HttpClient = HttpClientFactory.buildWebSocketClient()
    private val repoCoroutineScope = CoroutineScope(Dispatchers.Default)

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            httpClient,
            authTokenStore,
            userProfileStore,
            repoCoroutineScope,
        ).also { repo ->
            authCallbackHolder.onRefreshToken = { repo.tryRestoreSession() }
            authCallbackHolder.onAuthFailure = {
                repoCoroutineScope.launch { repo.signOut() }
            }
        }
    }
    private val realtimeClient: SupabaseRealtimeClient by lazy {
        SupabaseRealtimeClient(webSocketHttpClient, authTokenStore::getAuthToken, authCallbackHolder)
    }
    override val bingoRepository: BingoRepository by lazy {
        BingoRepositoryImpl(httpClient, authRepository, realtimeClient)
    }
    override val mediaRepository: MediaRepository by lazy { MediaRepositoryImpl(httpClient, authRepository) }
    override val remoteConfigRepository: RemoteConfigRepository by lazy { RemoteConfigRepositoryImpl(httpClient) }

    private val _appConfig = MutableStateFlow(AppConfig())
    override val appConfig: StateFlow<AppConfig> = _appConfig.asStateFlow()

    init {
        // Eagerly wire authCallbackHolder so token refresh is available before any HTTP request.
        authRepository
        repoCoroutineScope.launch {
            remoteConfigRepository
                .getConfig()
                .onSuccess { _appConfig.value = it }
        }
    }

    override val appScaffoldViewModel: AppScaffoldViewModel by lazy { AppScaffoldViewModel(authRepository) }
    override val viewCardViewModel: ViewCardViewModel by lazy { ViewCardViewModel(bingoRepository, mediaRepository, authRepository) }
    override val viewCardsViewModel: ViewCardsViewModel by lazy { ViewCardsViewModel(bingoRepository) }
    override val leaderboardViewModel: LeaderboardViewModel by lazy { LeaderboardViewModel(bingoRepository) }
    override val gameThemesViewModel: GameThemesViewModel by lazy { GameThemesViewModel(bingoRepository) }
    override val settingsViewModel: SettingsViewModel by lazy { SettingsViewModel(authRepository, mediaRepository) }
}

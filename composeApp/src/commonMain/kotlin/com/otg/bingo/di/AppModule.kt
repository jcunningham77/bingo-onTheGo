package com.otg.bingo.di

import com.otg.bingo.AppScaffoldViewModel
import com.otg.bingo.Secrets
import com.otg.bingo.ads.AdProvider
import com.otg.bingo.ads.AppLovinAdProvider
import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.analytics.FirebaseAnalyticsLogger
import com.otg.bingo.analytics.FirebaseCrashReporter
import com.otg.bingo.auth.SettingsViewModel
import com.otg.bingo.cards.ViewCardsViewModel
import com.otg.bingo.createcard.gamethemes.GameThemesViewModel
import com.otg.bingo.leaderboard.LeaderboardViewModel
import com.otg.bingo.model.AdConfig
import com.otg.bingo.model.AppConfig
import com.otg.bingo.model.toAdConfig
import com.otg.bingo.nav.SessionNavigator
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.AuthRepositoryImpl
import com.otg.bingo.repository.BingoRepository
import com.otg.bingo.repository.BingoRepositoryImpl
import com.otg.bingo.repository.MediaRepository
import com.otg.bingo.repository.MediaRepositoryImpl
import com.otg.bingo.repository.RemoteConfigRepository
import com.otg.bingo.repository.RemoteConfigRepositoryImpl
import com.otg.bingo.repository.UserConfigRepository
import com.otg.bingo.repository.UserConfigRepositoryImpl
import com.otg.bingo.repository.internal.AuthCallbackHolder
import com.otg.bingo.repository.internal.AuthTokenStore
import com.otg.bingo.repository.internal.AuthTokenStoreImpl
import com.otg.bingo.repository.internal.HttpClientFactory
import com.otg.bingo.repository.internal.SupabaseRealtimeClient
import com.otg.bingo.repository.internal.UserProfileStore
import com.otg.bingo.repository.internal.UserProfileStoreImpl
import com.otg.bingo.subscription.EntitlementRepository
import com.otg.bingo.subscription.RevenueCatEntitlementRepository
import com.otg.bingo.subscription.SubscriptionViewModel
import com.otg.bingo.viewcard.ViewCardViewModel
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

private val mainHttpClient = named("mainHttpClient")
private val webSocketHttpClient = named("webSocketHttpClient")

val appModule =
    module {
        single<UserProfileStore> { UserProfileStoreImpl() }
        single<AuthTokenStore> { AuthTokenStoreImpl() }
        single { AuthCallbackHolder() }
        single { CoroutineScope(Dispatchers.Default) }

        single<AnalyticsLogger> { FirebaseAnalyticsLogger() }
        single<CrashReporter> { FirebaseCrashReporter() }

        single<HttpClient>(mainHttpClient) { HttpClientFactory.build(get(), get()) }
        single<HttpClient>(webSocketHttpClient) { HttpClientFactory.buildWebSocketClient() }

        single<AuthRepository> {
            AuthRepositoryImpl(get(mainHttpClient), get(), get(), get(), get(), get()).also { repo ->
                val callbackHolder = get<AuthCallbackHolder>()
                callbackHolder.onRefreshToken = { repo.tryRestoreSession() }
                callbackHolder.onAuthFailure = {
                    get<CoroutineScope>().launch { repo.signOut() }
                }
            }
        }

        single {
            SupabaseRealtimeClient(get(webSocketHttpClient), get<AuthTokenStore>()::getAuthToken, get())
        }

        single<BingoRepository> { BingoRepositoryImpl(get(mainHttpClient), get(), get(), get(), get()) }
        single<MediaRepository> { MediaRepositoryImpl(get(mainHttpClient), get()) }
        single<RemoteConfigRepository> { RemoteConfigRepositoryImpl(get(mainHttpClient), get()) }
        single<UserConfigRepository> { UserConfigRepositoryImpl(get(mainHttpClient), get()) }
        single<EntitlementRepository> { RevenueCatEntitlementRepository(get(), get(), get(), get()) }
        single<AdProvider> { AppLovinAdProvider() }
        single<StateFlow<AdConfig>> {
            get<RemoteConfigRepository>()
                .getConfig()
                .map { it.getOrDefault(AppConfig()).toAdConfig() }
                .stateIn(get<CoroutineScope>(), SharingStarted.Eagerly, AdConfig())
        }

        single { SessionNavigator(get(), get()) }
        single { AppScaffoldViewModel(get(), get()) }
        single { ViewCardViewModel(get(), get(), get(), get()) }
        single { ViewCardsViewModel(get()) }
        single { LeaderboardViewModel(get()) }
        single { GameThemesViewModel(get()) }
        single { SettingsViewModel(get(), get()) }
        single { SubscriptionViewModel(get()) }
    }

private var koinStarted = false

fun initKoin(platformContext: Any? = null) {
    if (!koinStarted) {
        koinStarted = true
        Firebase.initialize(platformContext)
        startKoin { modules(appModule) }
        // Eagerly wire AuthRepository so authCallbackHolder is ready before any HTTP request.
        KoinPlatform.getKoin().get<AuthRepository>()
        // Eagerly configure RevenueCat at launch so entitlement status is ready before it's needed.
        KoinPlatform.getKoin().get<EntitlementRepository>()
        // No-ops until Secrets.appLovinSdkKey is set (AppLovin account not created yet).
        KoinPlatform.getKoin().get<AdProvider>().initialize(Secrets.appLovinSdkKey, platformContext)
        // Eagerly start fetching AdConfig so it's warm before the first AdBannerSlot/AdMrecSlot render.
        KoinPlatform.getKoin().get<StateFlow<AdConfig>>()
    }
}

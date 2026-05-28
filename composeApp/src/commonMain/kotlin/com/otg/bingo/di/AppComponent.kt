package com.otg.bingo.di

import com.otg.bingo.AppScaffoldViewModel
import com.otg.bingo.auth.SettingsViewModel
import com.otg.bingo.cards.ViewCardsViewModel
import com.otg.bingo.createcard.gamethemes.GameThemesViewModel
import com.otg.bingo.leaderboard.LeaderboardViewModel
import com.otg.bingo.model.AppConfig
import com.otg.bingo.repository.AuthRepository
import com.otg.bingo.repository.BingoRepository
import com.otg.bingo.repository.MediaRepository
import com.otg.bingo.repository.RemoteConfigRepository
import com.otg.bingo.repository.internal.AuthTokenStore
import com.otg.bingo.repository.internal.UserProfileStore
import com.otg.bingo.viewcard.ViewCardViewModel
import kotlinx.coroutines.flow.StateFlow

interface AppComponent {
    val userProfileStore: UserProfileStore
    val authTokenStore: AuthTokenStore

    val bingoRepository: BingoRepository
    val authRepository: AuthRepository
    val mediaRepository: MediaRepository
    val remoteConfigRepository: RemoteConfigRepository

    val appConfig: StateFlow<AppConfig>

    val appScaffoldViewModel: AppScaffoldViewModel
    val viewCardViewModel: ViewCardViewModel
    val viewCardsViewModel: ViewCardsViewModel
    val leaderboardViewModel: LeaderboardViewModel
    val gameThemesViewModel: GameThemesViewModel
    val settingsViewModel: SettingsViewModel
}

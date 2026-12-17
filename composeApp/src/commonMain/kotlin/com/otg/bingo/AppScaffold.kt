package com.otg.bingo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.otg.bingo.ads.AdBannerSlot
import com.otg.bingo.cards.MyCardsScreen
import com.otg.bingo.cards.ViewCardsMode
import com.otg.bingo.createcard.gamethemes.GameThemeScreen
import com.otg.bingo.leaderboard.LeaderboardScreen
import com.otg.bingo.nav.AppNavigator
import com.otg.bingo.nav.MainRoute
import com.otg.bingo.nav.SettingsRoute
import com.otg.bingo.nav.ViewCardRoute
import com.otg.bingo.nav.ViewCardsRoute
import com.otg.bingo.navigation.BrandingTopBarWithAvatar
import com.otg.bingo.util.loggi
import com.otg.bingo.viewcard.ViewCardMode
import org.koin.compose.koinInject

@Composable
fun AppScaffold(
    navigator: AppNavigator = koinInject(),
    viewModel: AppScaffoldViewModel = koinInject(),
) {
    val currentUserProfile by viewModel.userProfile().collectAsState(null)
    val currentTab = navigator.currentTab

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Add, null) },
                    label = {
                        Text(
                            "Create",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    selected = currentTab == MainRoute.CreateCard,
                    onClick = { navigator.selectTab(MainRoute.CreateCard) },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ViewList, null) },
                    label = {
                        Text(
                            "Cards",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    selected = currentTab == MainRoute.MyCards,
                    onClick = { navigator.selectTab(MainRoute.MyCards) },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.EmojiEvents, null) },
                    label = {
                        Text(
                            "Leaderboards",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    selected = currentTab == MainRoute.Leaderboard,
                    onClick = { navigator.selectTab(MainRoute.Leaderboard) },
                )
            }
        },
        topBar = {
            BrandingTopBarWithAvatar(currentUserProfile?.avatarUrl, onClick = { navigator.push(SettingsRoute) })
        },
    ) { paddingValues ->
        // FIXME top padding seems too large on Android 14
        loggi("Composing AppScaffold Box, currentTab = $currentTab")
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                NavDisplay(
                    backStack = navigator.tabBackStack,
                    onBack = { if (navigator.tabBackStack.size > 1) navigator.tabBackStack.removeLastOrNull() },
                    entryProvider =
                        entryProvider<MainRoute> {
                            entry<MainRoute.CreateCard> {
                                GameThemeScreen(
                                    onGameThemeSelected = { theme ->
                                        navigator.push(ViewCardRoute(ViewCardMode.Create(theme)))
                                    },
                                )
                            }
                            entry<MainRoute.MyCards> {
                                MyCardsScreen(
                                    onCardClick = { cardId -> navigator.push(ViewCardRoute(ViewCardMode.ViewOwn(cardId))) },
                                )
                            }
                            entry<MainRoute.Leaderboard> {
                                LeaderboardScreen(
                                    onUserClick = { user ->
                                        navigator.push(
                                            ViewCardsRoute(ViewCardsMode.ViewOther(user.userId, user.username, user.avatarUrl)),
                                        )
                                    },
                                )
                            }
                        },
                )
            }
            AdBannerSlot(modifier = Modifier.fillMaxWidth())
        }
    }
}

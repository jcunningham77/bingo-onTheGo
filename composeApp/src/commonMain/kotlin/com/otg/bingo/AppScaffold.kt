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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.otg.bingo.ads.AdBannerSlot
import com.otg.bingo.auth.SettingsScreen
import com.otg.bingo.cards.MyCardsScreen
import com.otg.bingo.createcard.gamethemes.GameThemeScreen
import com.otg.bingo.leaderboard.LeaderboardScreen
import com.otg.bingo.nav.MainRoute
import com.otg.bingo.navigation.BrandingTopBarWithAvatar
import com.otg.bingo.navigation.NavigateToSignIn
import com.otg.bingo.subscription.SubscriptionScreen
import com.otg.bingo.util.loggi
import com.otg.bingo.viewcard.ViewCardDialog
import com.otg.bingo.viewcard.ViewCardMode
import org.koin.compose.koinInject

@Composable
fun AppScaffold(viewModel: AppScaffoldViewModel = koinInject()) {
    val currentUserProfile by viewModel.userProfile().collectAsState(null)
    val currentTab = viewModel.currentTab
    var activeDialogMode by viewModel::activeDialogMode
    var profileAvatarClicked by viewModel::profileAvatarClicked
    var signedOut by viewModel::signedOut

    // AppScaffold is only ever shown once a user is signed in, so a transition from a
    // non-null to a null profile means the session ended out from under us (e.g. a 401
    // from the API triggered an automatic sign-out) rather than the user never having
    // signed in — route to the sign-in screen the same as an explicit sign-out would.
    var hasSeenSignedInUser by viewModel::hasSeenSignedInUser
    LaunchedEffect(currentUserProfile) {
        if (currentUserProfile != null) {
            hasSeenSignedInUser = true
        } else if (hasSeenSignedInUser) {
            signedOut = true
        }
    }
    if (signedOut) {
        NavigateToSignIn()
        return
    }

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
                    onClick = { viewModel.selectTab(MainRoute.CreateCard) },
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
                    onClick = { viewModel.selectTab(MainRoute.MyCards) },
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
                    onClick = { viewModel.selectTab(MainRoute.Leaderboard) },
                )
            }
        },
        topBar = {
            BrandingTopBarWithAvatar(currentUserProfile?.avatarUrl, onClick = { profileAvatarClicked = 1 })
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
                    backStack = viewModel.backStack,
                    onBack = { if (viewModel.backStack.size > 1) viewModel.backStack.removeLastOrNull() },
                    entryProvider =
                        entryProvider<MainRoute> {
                            entry<MainRoute.CreateCard> {
                                GameThemeScreen(
                                    onGameThemeSelected = { theme -> activeDialogMode = ViewCardMode.Create(theme) },
                                )
                            }
                            entry<MainRoute.MyCards> {
                                MyCardsScreen(
                                    onNavigateToLeaderboard = { viewModel.selectTab(MainRoute.Leaderboard) },
                                )
                            }
                            entry<MainRoute.Leaderboard> { LeaderboardScreen() }
                        },
                )
            }
            AdBannerSlot(modifier = Modifier.fillMaxWidth())
        }
    }

    if (profileAvatarClicked != null) {
        SettingsScreen(
            onClose = { profileAvatarClicked = null },
            onSignedOut = { signedOut = true },
            onManageSubscription = { viewModel.showSubscriptionScreen = true },
        )
    }

    if (viewModel.showSubscriptionScreen) {
        SubscriptionScreen(onClose = { viewModel.showSubscriptionScreen = false })
    }

    val dialogMode = activeDialogMode
    if (dialogMode != null) {
        ViewCardDialog(
            dialogMode,
            onClose = { activeDialogMode = null },
            onCreateCardSuccess = { cardId ->
                activeDialogMode = ViewCardMode.ViewOwn(cardId)
            },
        )
    }
}

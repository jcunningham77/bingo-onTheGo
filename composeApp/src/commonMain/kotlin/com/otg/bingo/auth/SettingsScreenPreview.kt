package com.otg.bingo.auth

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun SettingsContentPreview_Idle_Light() {
    BingoTheme(darkTheme = false) {
        SettingsContent(
            paddingValues = PaddingValues(0.dp),
            avatarUrl = null,
            uploadState = SettingsViewModel.UploadState.Idle,
            onAvatarClick = {},
            onSignOut = {},
        )
    }
}

@Preview
@Composable
internal fun SettingsContentPreview_Idle_Dark() {
    BingoTheme(darkTheme = true) {
        SettingsContent(
            paddingValues = PaddingValues(0.dp),
            avatarUrl = null,
            uploadState = SettingsViewModel.UploadState.Idle,
            onAvatarClick = {},
            onSignOut = {},
        )
    }
}

@Preview
@Composable
internal fun SettingsContentPreview_Loading_Light() {
    BingoTheme(darkTheme = false) {
        SettingsContent(
            paddingValues = PaddingValues(0.dp),
            avatarUrl = null,
            uploadState = SettingsViewModel.UploadState.Loading,
            onAvatarClick = {},
            onSignOut = {},
        )
    }
}

@Preview
@Composable
internal fun SettingsContentPreview_Loading_Dark() {
    BingoTheme(darkTheme = true) {
        SettingsContent(
            paddingValues = PaddingValues(0.dp),
            avatarUrl = null,
            uploadState = SettingsViewModel.UploadState.Loading,
            onAvatarClick = {},
            onSignOut = {},
        )
    }
}

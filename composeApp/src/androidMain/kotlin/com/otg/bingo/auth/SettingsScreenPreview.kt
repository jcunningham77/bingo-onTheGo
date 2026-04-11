package com.otg.bingo.auth

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    SettingsContent(
        paddingValues = PaddingValues(0.dp),
        avatarUrl = null,
        uploadState = SettingsViewModel.UploadState.Idle,
        onAvatarClick = {},
        onSignOut = {},
    )
}

package com.otg.bingo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.otg.bingo.theme.BingoTheme

@Preview
@Composable
private fun BrandBannerStackedTextPreview() {
    BingoTheme {
        BrandBannerStackedText()
    }
}

@Preview
@Composable
private fun BrandingTopBarWithAvatarPreview() {
    BingoTheme {
        BrandingTopBarWithAvatar(null)
    }
}

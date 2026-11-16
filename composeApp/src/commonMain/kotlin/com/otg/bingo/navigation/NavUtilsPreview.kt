package com.otg.bingo.navigation

import androidx.compose.runtime.Composable
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

// region BrandingTopBar

@Preview
@Composable
internal fun BrandingTopBarPreview_Light() {
    BingoTheme(darkTheme = false) {
        BrandingTopBar()
    }
}

@Preview
@Composable
internal fun BrandingTopBarPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BrandingTopBar()
    }
}

// endregion

// region BrandingTopBarWithAvatar

@Preview
@Composable
internal fun BrandingTopBarWithAvatarPreview_Light() {
    BingoTheme(darkTheme = false) {
        BrandingTopBarWithAvatar(avatarUrl = null)
    }
}

@Preview
@Composable
internal fun BrandingTopBarWithAvatarPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BrandingTopBarWithAvatar(avatarUrl = null)
    }
}

// endregion

// region Avatar

@Preview
@Composable
internal fun AvatarPreview_Light() {
    BingoTheme(darkTheme = false) {
        Avatar(avatarUrl = null)
    }
}

@Preview
@Composable
internal fun AvatarPreview_Dark() {
    BingoTheme(darkTheme = true) {
        Avatar(avatarUrl = null)
    }
}

// endregion

// region BrandBanner

@Preview
@Composable
internal fun BrandBannerPreview_Light() {
    BingoTheme(darkTheme = false) {
        BrandBanner()
    }
}

@Preview
@Composable
internal fun BrandBannerPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BrandBanner()
    }
}

// endregion

// region BrandBannerText

@Preview
@Composable
internal fun BrandBannerTextPreview_Light() {
    BingoTheme(darkTheme = false) {
        BrandBannerText()
    }
}

@Preview
@Composable
internal fun BrandBannerTextPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BrandBannerText()
    }
}

// endregion

// region BrandBannerStackedText

@Preview
@Composable
internal fun BrandBannerStackedTextPreview_Light() {
    BingoTheme(darkTheme = false) {
        BrandBannerStackedText()
    }
}

@Preview
@Composable
internal fun BrandBannerStackedTextPreview_Dark() {
    BingoTheme(darkTheme = true) {
        BrandBannerStackedText()
    }
}

// endregion

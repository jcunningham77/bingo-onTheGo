package com.otg.bingo.auth

import androidx.compose.runtime.Composable
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun GoogleSignInButtonPreview_Light() {
    BingoTheme(darkTheme = false) {
        GoogleSignInButton()
    }
}

@Preview
@Composable
internal fun GoogleSignInButtonPreview_Dark() {
    BingoTheme(darkTheme = true) {
        GoogleSignInButton()
    }
}

@Preview
@Composable
internal fun EmailSignInButtonPreview_Light() {
    BingoTheme(darkTheme = false) {
        EmailSignInButton()
    }
}

@Preview
@Composable
internal fun EmailSignInButtonPreview_Dark() {
    BingoTheme(darkTheme = true) {
        EmailSignInButton()
    }
}

@Preview
@Composable
internal fun AppleSignInButtonPreview_Light() {
    BingoTheme(darkTheme = false) {
        AppleSignInButton()
    }
}

@Preview
@Composable
internal fun AppleSignInButtonPreview_Dark() {
    BingoTheme(darkTheme = true) {
        AppleSignInButton()
    }
}

@Preview
@Composable
internal fun FacebookSignInButtonPreview_Light() {
    BingoTheme(darkTheme = false) {
        FacebookSignInButton()
    }
}

@Preview
@Composable
internal fun FacebookSignInButtonPreview_Dark() {
    BingoTheme(darkTheme = true) {
        FacebookSignInButton()
    }
}

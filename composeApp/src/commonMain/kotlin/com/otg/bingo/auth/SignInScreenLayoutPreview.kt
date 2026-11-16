package com.otg.bingo.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otg.bingo.theme.BingoTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun SignInScreenLayoutPreview_Light() {
    BingoTheme(darkTheme = false) {
        SignInScreenLayout {
            GoogleSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
            SignInButtonSpacer()
            FacebookSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
            SignInButtonSpacer()
            EmailSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
        }
    }
}

@Preview
@Composable
internal fun SignInScreenLayoutPreview_Dark() {
    BingoTheme(darkTheme = true) {
        SignInScreenLayout {
            GoogleSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
            SignInButtonSpacer()
            FacebookSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
            SignInButtonSpacer()
            EmailSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
        }
    }
}

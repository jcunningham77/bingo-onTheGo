package com.otg.bingo.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true)
@Composable
fun GoogleSignInButtonPreview() {
    GoogleSignInButton(modifier = Modifier.height(48.dp).fillMaxWidth(.80f))
}

@Preview(showBackground = true)
@Composable
fun GoogleSignInButtonTallPreview() {
    GoogleSignInButton(modifier = Modifier.height(64.dp).fillMaxWidth(.80f))
}

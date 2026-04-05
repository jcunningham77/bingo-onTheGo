package com.otg.bingo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.otg.bingo.auth.EmailSignInScreen
import com.otg.bingo.navigation.BrandingTopBar

@Composable
fun IosSignInScreen(
    onAppleSignInRequested: () -> Unit,
    onFacebookSignInRequested: () -> Unit,
) {
    var showEmailSignIn by remember { mutableStateOf(false) }

    if (showEmailSignIn) {
        EmailSignInScreen(
            onSuccess = { IosApp.authState.value = IosAuthState.SignedIn },
            onBack = { showEmailSignIn = false },
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { BrandingTopBar() },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(
                onClick = onAppleSignInRequested,
                modifier = Modifier.size(width = 175.dp, height = 40.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
                shape = RectangleShape,
            ) {
                Text("Sign in with Apple")
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onFacebookSignInRequested,
                modifier = Modifier.size(width = 175.dp, height = 40.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1877F2),
                        contentColor = Color.White,
                    ),
                shape = RectangleShape,
            ) {
                Text("Continue with Facebook")
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { showEmailSignIn = true },
                modifier = Modifier.size(width = 175.dp, height = 40.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                shape = RectangleShape,
            ) {
                Text("Sign in with Email")
            }
        }
    }
}

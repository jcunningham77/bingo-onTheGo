package com.otg.bingo.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.facebook_icon
import org.jetbrains.compose.resources.painterResource

@Composable
fun EmailSignInButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
        shape = RoundedCornerShape(4.dp),
    ) {
        Icon(Icons.Default.Mail, null)
        Spacer(Modifier.width(6.dp))
        Text("Sign in with Email")
    }
}

@Composable
fun FacebookSignInButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4267b2),
                contentColor = Color.White,
            ),
        shape = RoundedCornerShape(4.dp),
    ) {
        Icon(
            painter = painterResource(Res.drawable.facebook_icon),
            contentDescription = null,
            tint = Color.Unspecified,
        )
        Spacer(Modifier.width(6.dp))
        Text("Sign in with Facebook")
    }
}

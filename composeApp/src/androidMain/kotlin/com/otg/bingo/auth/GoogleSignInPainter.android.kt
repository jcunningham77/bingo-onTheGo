package com.otg.bingo.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.otg.bingo.R

@Composable
actual fun googleSignInPainter(): Painter = painterResource(R.drawable.sign_in_w_google_light)

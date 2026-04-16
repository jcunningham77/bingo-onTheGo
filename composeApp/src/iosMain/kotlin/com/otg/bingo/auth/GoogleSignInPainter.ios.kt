package com.otg.bingo.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.bingo_empty
import org.jetbrains.compose.resources.painterResource

// TODO: Replace bingo_empty with the real Google sign-in button image:
//   1. Export sign_in_w_google_light.png (or .svg) from the Android vector drawable
//   2. Add it to commonMain/composeResources/drawable/sign_in_w_google_light.png
//   3. Change this to: painterResource(Res.drawable.sign_in_w_google_light)
@Composable
actual fun googleSignInPainter(): Painter = painterResource(Res.drawable.bingo_empty)

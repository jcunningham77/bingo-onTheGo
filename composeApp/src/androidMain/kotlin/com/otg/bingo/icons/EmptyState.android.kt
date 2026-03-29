package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.bingoemptystate
import org.jetbrains.compose.resources.painterResource

@Composable
actual fun emptyStatePainter(): Painter = painterResource(Res.drawable.bingoemptystate)
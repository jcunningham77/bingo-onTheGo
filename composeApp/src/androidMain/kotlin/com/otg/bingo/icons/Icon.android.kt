package com.otg.bingo.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.default_avatar
import org.jetbrains.compose.resources.painterResource

@Composable
actual fun defaultAvatarPainter(): Painter = painterResource(Res.drawable.default_avatar)

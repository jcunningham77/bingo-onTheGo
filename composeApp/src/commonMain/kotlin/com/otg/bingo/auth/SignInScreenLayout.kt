package com.otg.bingo.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otg.bingo.navigation.BrandBanner

private val PrimaryBlue = Color(0xFF0061A4)

private data class ShineSpec(
    val widthDp: Dp,
    val heightDp: Dp,
    val alpha: Float,
    val rotation: Float,
    val offsetX: Dp,
    val offsetY: Dp,
)

private val shineSpecs =
    listOf(
        ShineSpec(90.dp, 210.dp, 0.20f, 30f, (-25).dp, (-75).dp),
        ShineSpec(45.dp, 210.dp, 0.12f, 30f, 58.dp, (-55).dp),
        ShineSpec(70.dp, 175.dp, 0.10f, 30f, 115.dp, (-25).dp),
        ShineSpec(35.dp, 155.dp, 0.07f, 30f, 175.dp, (-45).dp),
        ShineSpec(55.dp, 165.dp, 0.08f, 30f, (-65).dp, 5.dp),
        ShineSpec(30.dp, 145.dp, 0.05f, 30f, 220.dp, (-5).dp),
    )

private object WaveBottomShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path =
            Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.72f)
                cubicTo(
                    size.width * 0.75f,
                    size.height * 1.38f,
                    size.width * 0.25f,
                    size.height * 1.38f,
                    0f,
                    size.height * 0.72f,
                )
                close()
            }
        return Outline.Generic(path)
    }
}

@Composable
fun SignInScreenLayout(buttons: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.44f)
                    .clip(WaveBottomShape)
                    .background(PrimaryBlue),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.fillMaxSize()) {
                shineSpecs.forEach { spec ->
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopStart)
                                .offset(x = spec.offsetX, y = spec.offsetY)
                                .width(spec.widthDp)
                                .height(spec.heightDp)
                                .rotate(spec.rotation)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = spec.alpha)),
                    )
                }
            }
            BrandBanner()
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            buttons()
        }
    }
}

@Composable
fun SignInButtonSpacer() = Spacer(Modifier.height(16.dp))

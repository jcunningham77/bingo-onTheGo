package com.otg.bingo.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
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
        ShineSpec(38.dp, 500.dp, 0.18f, 28f, (-40).dp, (-100).dp),
        ShineSpec(22.dp, 500.dp, 0.10f, 28f, 20.dp, (-100).dp),
        ShineSpec(34.dp, 500.dp, 0.14f, 28f, 80.dp, (-100).dp),
        ShineSpec(18.dp, 500.dp, 0.08f, 28f, 155.dp, (-100).dp),
        ShineSpec(42.dp, 500.dp, 0.12f, 28f, 215.dp, (-100).dp),
        ShineSpec(20.dp, 500.dp, 0.06f, 28f, 285.dp, (-100).dp),
    )

private object WaveBottomShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path =
            Path().apply {
                val edgeY = size.height * 0.68f
                val waveDepth = size.height * 1.32f
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, edgeY)
                cubicTo(
                    size.width,
                    size.height * 1.0f,
                    size.width * 0.65f,
                    waveDepth,
                    size.width * 0.5f,
                    waveDepth,
                )
                cubicTo(
                    size.width * 0.35f,
                    waveDepth,
                    0f,
                    size.height * 1.0f,
                    0f,
                    edgeY,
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
            Canvas(modifier = Modifier.fillMaxSize()) {
                shineSpecs.forEach { spec ->
                    val w = spec.widthDp.toPx()
                    val h = spec.heightDp.toPx()
                    val ox = spec.offsetX.toPx()
                    val oy = spec.offsetY.toPx()
                    withTransform({
                        rotate(degrees = spec.rotation, pivot = Offset(ox + w / 2f, oy + h / 2f))
                    }) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = spec.alpha),
                            topLeft = Offset(ox, oy),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(w / 2f),
                        )
                    }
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

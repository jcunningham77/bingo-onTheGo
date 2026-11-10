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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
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
import com.otg.bingo.navigation.BrandBannerStackedText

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
        ShineSpec(22.dp, 400.dp, 0.10f, 28f, 20.dp, (-100).dp),
        ShineSpec(34.dp, 400.dp, 0.14f, 28f, 80.dp, (0).dp),
        ShineSpec(18.dp, 300.dp, 0.08f, 28f, 155.dp, (-25).dp),
        ShineSpec(42.dp, 400.dp, 0.12f, 28f, 215.dp, (-50).dp),
        ShineSpec(20.dp, 300.dp, 0.06f, 28f, 285.dp, (25).dp),
        ShineSpec(20.dp, 350.dp, 0.06f, 28f, 300.dp, (0).dp),
    )

private object WaveBottomShape : Shape {
    // Y positions as fractions of box height (larger value = lower on screen).
    // See sign-in screen diagram for point numbering:
    //   1=leftCubitLeftEdge  2=leftCubitWaveDepth  3=leftCubitRightEdge
    //   4=rightCubitLeftEdge 5=rightCubitWaveDepth 6=rightCubitRightEdge
    private val leftCubitLeftEdge = 0.61f
    private val leftCubitWaveDepth = 0.82f
    private val leftCubitRightEdge = 0.58f
    private val rightCubitLeftEdge = 0.60f
    private val rightCubitWaveDepth = 0.42f
    private val rightCubitRightEdge = 0.65f

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path =
            Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * rightCubitRightEdge)
                // Right cubic: right edge → centre
                cubicTo(
                    size.width,
                    size.height * rightCubitRightEdge,
                    size.width * 0.65f,
                    size.height * rightCubitWaveDepth,
                    size.width * 0.5f,
                    size.height * rightCubitLeftEdge,
                )
                // Left cubic: centre → left edge
                cubicTo(
                    size.width * 0.50f,
                    size.height * leftCubitRightEdge,
                    size.width * 0.35f,
                    size.height * leftCubitWaveDepth,
                    0f,
                    size.height * leftCubitLeftEdge,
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
                    .fillMaxHeight(0.74f)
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
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 150.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                BrandBannerStackedText(MaterialTheme.colorScheme.onPrimary)
            }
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

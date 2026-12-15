package com.otg.bingo.viewcard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import onthegobingo.composeapp.generated.resources.Res
import onthegobingo.composeapp.generated.resources.luckiest_guy
import org.jetbrains.compose.resources.Font as ResFont

private const val BINGO_TEXT = "BINGO!"

@Composable
fun BingoCelebrationOverlay(
    onNavigateToLeaderboard: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val primary = MaterialTheme.colorScheme.primary

    val overlayScale = remember { Animatable(0.85f) }
    val overlayAlpha = remember { Animatable(0f) }
    val cellScales = remember { List(9) { Animatable(0f) } }
    // 0f = primaryContainer, 1f = primary; lerp'd at render time
    val cellColorProgress = remember { List(9) { Animatable(0f) } }
    val checkmarkScale = remember { Animatable(0f) }
    val bingoLetterScales = remember { List(BINGO_TEXT.length) { Animatable(0f) } }
    var showPrompt by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Overlay entrance (parallel with Phase 1)
        launch {
            overlayScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
        }
        launch {
            overlayAlpha.animateTo(1f, tween(200))
        }

        // Phase 1: grid cells pop in with stagger + color pulse.
        // Fire-and-forget (no join on the full spring tail) so the next phase
        // starts on a predictable clock instead of waiting for overshoot to settle.
        val cellStaggerMs = 70L
        cellScales.forEachIndexed { index, anim ->
            launch {
                delay(index * cellStaggerMs)
                anim.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                )
            }
            launch {
                delay(index * cellStaggerMs)
                cellColorProgress[index].animateTo(1f, tween(120))
                cellColorProgress[index].animateTo(0f, tween(120))
            }
        }
        delay(cellScales.size * cellStaggerMs)

        // Phase 2: checkmark spring-pops in with overshoot.
        // Fire-and-forget so Phase 3 starts on a fixed clock instead of
        // waiting for this bouncy spring's full settle/ringdown.
        launch {
            checkmarkScale.animateTo(
                1.5f,
                spring(
                    dampingRatio = Spring.DampingRatioHighBouncy,
                    stiffness = Spring.StiffnessVeryLow,
                ),
            )
        }
        delay(300)

        // Phase 3: BINGO! letters pop in one by one
        val letterStaggerMs = 50L
        bingoLetterScales.forEachIndexed { index, anim ->
            launch {
                delay(index * letterStaggerMs)
                anim.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
        }
        delay(bingoLetterScales.size * letterStaggerMs + 250)

        delay(700)
        showPrompt = true
    }

    CelebrationCard(
        modifier =
            modifier.graphicsLayer {
                scaleX = overlayScale.value
                scaleY = overlayScale.value
                alpha = overlayAlpha.value
            },
    ) {
        AnimatedContent(
            targetState = showPrompt,
            transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
            label = "bingo-phase",
        ) { isPrompt ->
            if (isPrompt) {
                BingoCelebrationPromptContent(
                    onNavigateToLeaderboard = onNavigateToLeaderboard,
                    onDismiss = onDismiss,
                )
            } else {
                BingoCelebrationAnimationContent(
                    cellScales = cellScales.map { it.value },
                    cellColors = cellColorProgress.map { lerp(primaryContainer, primary, it.value) },
                    checkmarkScale = checkmarkScale.value,
                    bingoLetterScales = bingoLetterScales.map { it.value },
                )
            }
        }
    }
}

// Both *Content composables below assume this card background — previews must wrap in it too.
@Composable
internal fun CelebrationCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
internal fun BingoCelebrationAnimationContent(
    cellScales: List<Float>,
    cellColors: List<androidx.compose.ui.graphics.Color>,
    checkmarkScale: Float,
    bingoLetterScales: List<Float>,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(24.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                repeat(3) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { col ->
                            val index = row * 3 + col
                            Box(
                                modifier =
                                    Modifier
                                        .size(64.dp)
                                        .scale(cellScales[index])
                                        .background(
                                            color = cellColors[index],
                                            shape = MaterialTheme.shapes.medium,
                                        ).border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outline,
                                            shape = MaterialTheme.shapes.medium,
                                        ),
                            )
                        }
                    }
                }
            }
            Box(
                modifier =
                    Modifier
                        .size(96.dp)
                        .scale(checkmarkScale)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(70.dp),
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
        Row {
            val luckiestGuy = FontFamily(ResFont(Res.font.luckiest_guy))
            BINGO_TEXT.forEachIndexed { i, letter ->
                Text(
                    fontFamily = luckiestGuy,
                    text = letter.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.scale(bingoLetterScales[i]),
                )
            }
        }
    }
}

@Composable
internal fun BingoCelebrationPromptContent(
    onNavigateToLeaderboard: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(24.dp),
    ) {
        Text(
            text = "You got Bingo!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "All 9 tiles complete!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onNavigateToLeaderboard) {
            Text("Go to Leaderboards")
        }
        TextButton(onClick = onDismiss) {
            Text("Stay here")
        }
    }
}

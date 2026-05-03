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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BingoCelebrationOverlay(
    onNavigateToLeaderboard: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cellScales = remember { List(9) { Animatable(0f) } }
    val checkmarkScale = remember { Animatable(0f) }
    val bingoScale = remember { Animatable(0f) }
    var showPrompt by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Phase 1: grid cells pop in with stagger
        val cellJobs =
            cellScales.mapIndexed { index, anim ->
                launch {
                    delay(index * 60L)
                    anim.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
            }
        cellJobs.forEach { it.join() }

        delay(100)

        // Phase 2: checkmark spring-pops in with overshoot
        checkmarkScale.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )

        delay(200)

        // Phase 3: BINGO! text bounces in
        bingoScale.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )

        delay(1200)
        showPrompt = true
    }

    Box(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = showPrompt,
            transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
            label = "bingo-phase",
        ) { isPrompt ->
            if (isPrompt) {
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
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    // Grid with checkmark overlaid at center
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
                                                    .scale(cellScales[index].value)
                                                    .background(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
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
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier =
                                Modifier
                                    .size(96.dp)
                                    .scale(checkmarkScale.value),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "BINGO!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.scale(bingoScale.value),
                    )
                }
            }
        }
    }
}

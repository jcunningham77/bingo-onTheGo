package com.otg.bingo.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme =
    lightColorScheme(
        primary = Blue40,
        onPrimary = Neutral100,
        primaryContainer = Blue90,
        onPrimaryContainer = Blue10,
        secondary = Cyan40,
        onSecondary = Neutral100,
        secondaryContainer = Cyan90,
        onSecondaryContainer = Cyan10,
        tertiary = Amber40,
        onTertiary = Neutral100,
        tertiaryContainer = Amber90,
        onTertiaryContainer = Amber10,
        error = Error40,
        onError = Neutral100,
        errorContainer = Error90,
        onErrorContainer = Error10,
        surface = Neutral99,
        onSurface = Neutral10,
        surfaceVariant = NeutralVar90,
        onSurfaceVariant = NeutralVar30,
        outline = NeutralVar50,
        outlineVariant = NeutralVar80,
        scrim = Scrim,
        inverseSurface = Neutral20,
        inverseOnSurface = Neutral95,
        inversePrimary = Blue80,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = Blue80,
        onPrimary = Blue20,
        primaryContainer = Blue30,
        onPrimaryContainer = Blue90,
        secondary = Cyan80,
        onSecondary = Cyan20,
        secondaryContainer = Cyan30,
        onSecondaryContainer = Cyan90,
        tertiary = Amber80,
        onTertiary = Amber20,
        tertiaryContainer = Amber30,
        onTertiaryContainer = Amber90,
        error = Error80,
        onError = Error20,
        errorContainer = Error30,
        onErrorContainer = Error90,
        surface = Neutral10,
        onSurface = Neutral90,
        surfaceVariant = NeutralVar30,
        onSurfaceVariant = NeutralVar80,
        outline = NeutralVar60,
        outlineVariant = NeutralVar30,
        scrim = Scrim,
        inverseSurface = Neutral90,
        inverseOnSurface = Neutral20,
        inversePrimary = Blue40,
    )

private val BingoShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

@Composable
fun BingoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        shapes = BingoShapes,
        content = content,
    )
}

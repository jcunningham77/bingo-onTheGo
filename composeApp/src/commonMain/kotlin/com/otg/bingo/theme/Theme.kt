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
        primary = Purple40,
        onPrimary = Neutral100,
        primaryContainer = Purple90,
        onPrimaryContainer = Purple10,
        secondary = Coral40,
        onSecondary = Neutral100,
        secondaryContainer = Coral90,
        onSecondaryContainer = Coral10,
        tertiary = Teal40,
        onTertiary = Neutral100,
        tertiaryContainer = Teal90,
        onTertiaryContainer = Teal10,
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
        inversePrimary = Purple80,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = Purple80,
        onPrimary = Purple20,
        primaryContainer = Purple30,
        onPrimaryContainer = Purple90,
        secondary = Coral80,
        onSecondary = Coral20,
        secondaryContainer = Coral30,
        onSecondaryContainer = Coral90,
        tertiary = Teal80,
        onTertiary = Teal20,
        tertiaryContainer = Teal30,
        onTertiaryContainer = Teal90,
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
        inversePrimary = Purple40,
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

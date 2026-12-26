package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SpaTealPrimary,
    onPrimary = Color.White,
    primaryContainer = SpaTealContainer,
    onPrimaryContainer = SpaTealOnContainer,
    secondary = SpaApricotSecondary,
    onSecondary = Color.White,
    secondaryContainer = SpaApricotContainer,
    onSecondaryContainer = SpaApricotOnContainer,
    tertiary = SpaHoneyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SpaHoneyContainer,
    onTertiaryContainer = SpaHoneyOnContainer,
    background = CreamBackground,
    onBackground = CharcoalInk,
    surface = PureWarmSurface,
    onSurface = CharcoalInk,
    surfaceVariant = OatSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = PureWarmSurface,
    surfaceContainerLow = OatSurfaceContainer,
    surfaceContainer = OatSurfaceVariant,
    surfaceContainerHigh = OatSurfaceContainerHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorRose,
    onError = Color.White,
    errorContainer = ErrorRoseContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = SpaTealLight,
    onPrimary = Color(0xFF003739),
    primaryContainer = Color(0xFF0E4D50),
    onPrimaryContainer = SpaTealContainer,
    secondary = SpaApricotLight,
    onSecondary = Color(0xFF4F1D09),
    secondaryContainer = Color(0xFF6B2D14),
    onSecondaryContainer = SpaApricotContainer,
    tertiary = SpaHoneyLight,
    onTertiary = Color(0xFF3E2600),
    tertiaryContainer = Color(0xFF5D3B00),
    onTertiaryContainer = SpaHoneyContainer,
    background = SlateDarkBackground,
    onBackground = SlateDarkInk,
    surface = SlateDarkSurface,
    onSurface = SlateDarkInk,
    surfaceVariant = SlateDarkSurfaceContainer,
    onSurfaceVariant = SlateDarkMuted,
    surfaceContainerLowest = Color(0xFF0A1011),
    surfaceContainerLow = SlateDarkSurface,
    surfaceContainer = SlateDarkSurfaceContainer,
    surfaceContainerHigh = SlateDarkSurfaceContainerHigh,
    outline = SlateDarkOutline,
    outlineVariant = Color(0xFF253537),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = ErrorRoseContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GuauSpaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

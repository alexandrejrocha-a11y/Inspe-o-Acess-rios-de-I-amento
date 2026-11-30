package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Industrial dark color scheme for IçaCheck. */
private val DarkColorScheme = darkColorScheme(
    primary = SafetyOrangeDark,
    onPrimary = OnSafetyOrangeDark,
    primaryContainer = SafetyOrangeContainerDark,
    onPrimaryContainer = OnSafetyOrangeContainerDark,
    secondary = NavyForgeDark,
    onSecondary = OnNavyForgeDark,
    secondaryContainer = NavyForgeContainerDark,
    onSecondaryContainer = OnNavyForgeContainerDark,
    tertiary = SteelTealDark,
    onTertiary = OnSteelTealDark,
    tertiaryContainer = SteelTealContainerDark,
    onTertiaryContainer = OnSteelTealContainerDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = StatusRejectedDark,
    onError = StatusRejectedContainerDark,
    errorContainer = StatusRejectedContainerDark,
    onErrorContainer = StatusRejectedContainer
)

private val LightColorScheme = lightColorScheme(
    primary = SafetyOrange,
    onPrimary = OnSafetyOrange,
    primaryContainer = SafetyOrangeContainer,
    onPrimaryContainer = OnSafetyOrangeContainer,
    secondary = NavyForge,
    onSecondary = OnNavyForge,
    secondaryContainer = NavyForgeContainer,
    onSecondaryContainer = OnNavyForgeContainer,
    tertiary = SteelTeal,
    onTertiary = OnSteelTeal,
    tertiaryContainer = SteelTealContainer,
    onTertiaryContainer = OnSteelTealContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusRejected,
    onError = OnSafetyOrange,
    errorContainer = StatusRejectedContainer,
    onErrorContainer = StatusRejected
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun IcaCheckTheme(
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

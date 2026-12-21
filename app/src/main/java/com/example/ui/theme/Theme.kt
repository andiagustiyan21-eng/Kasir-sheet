package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppDarkMode
import com.example.data.preferences.AppThemePreset

val MintLightScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
    inversePrimary = MintPrimaryDark,
    secondary = MintSecondary,
    onSecondary = MintOnSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = MintOnSecondaryContainer,
    tertiary = MintTertiary,
    onTertiary = MintOnTertiary,
    tertiaryContainer = MintTertiaryContainer,
    onTertiaryContainer = MintOnTertiaryContainer,
    background = MintBackground,
    onBackground = MintInk,
    surface = MintSurface,
    onSurface = MintInk,
    surfaceVariant = MintSurfaceVariant,
    onSurfaceVariant = MintInkMuted,
    surfaceTint = MintPrimary,
    inverseSurface = MintDarkSurface,
    inverseOnSurface = MintDarkInk,
    outline = MintOutline,
    outlineVariant = MintOutlineVariant,
    scrim = ThemeScrim,
    surfaceBright = MintLightSurfaceBright,
    surfaceDim = MintLightSurfaceDim,
    surfaceContainerLowest = MintLightSurfaceContainerLowest,
    surfaceContainerLow = MintLightSurfaceContainerLow,
    surfaceContainer = MintLightSurfaceContainer,
    surfaceContainerHigh = MintLightSurfaceContainerHigh,
    surfaceContainerHighest = MintLightSurfaceContainerHighest,
    error = DangerRed,
    onError = DangerOnError,
    errorContainer = DangerContainer,
    onErrorContainer = DangerOnContainer
)

val MintDarkScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = MintOnPrimaryDark,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = MintOnContainerDark,
    inversePrimary = MintPrimary,
    secondary = MintSecondaryDark,
    onSecondary = MintOnSecondaryDark,
    secondaryContainer = MintSecondaryContainerDark,
    onSecondaryContainer = MintOnSecondaryContainerDark,
    tertiary = MintTertiaryDark,
    onTertiary = MintOnTertiaryDark,
    tertiaryContainer = MintTertiaryContainerDark,
    onTertiaryContainer = MintOnTertiaryContainerDark,
    background = MintDarkBackground,
    onBackground = MintDarkInk,
    surface = MintDarkSurface,
    onSurface = MintDarkInk,
    surfaceVariant = MintDarkSurfaceVariant,
    onSurfaceVariant = MintDarkInkMuted,
    surfaceTint = MintPrimaryDark,
    inverseSurface = MintDarkInk,
    inverseOnSurface = MintInk,
    outline = MintDarkOutline,
    outlineVariant = MintDarkOutlineVariant,
    scrim = ThemeScrim,
    surfaceBright = MintDarkSurfaceBright,
    surfaceDim = MintDarkSurfaceDim,
    surfaceContainerLowest = MintDarkSurfaceContainerLowest,
    surfaceContainerLow = MintDarkSurfaceContainerLow,
    surfaceContainer = MintDarkSurfaceContainer,
    surfaceContainerHigh = MintDarkSurfaceContainerHigh,
    surfaceContainerHighest = MintDarkSurfaceContainerHighest,
    error = DangerRedDark,
    onError = DangerOnErrorDark,
    errorContainer = DangerContainerDark,
    onErrorContainer = DangerOnContainerDark
)

val WarmLightScheme = lightColorScheme(
    primary = WarmPrimary,
    onPrimary = WarmOnPrimary,
    primaryContainer = WarmContainer,
    onPrimaryContainer = WarmOnContainer,
    inversePrimary = WarmPrimaryDark,
    secondary = WarmSecondary,
    onSecondary = WarmOnSecondary,
    secondaryContainer = WarmSecondaryContainer,
    onSecondaryContainer = WarmOnSecondaryContainer,
    tertiary = WarmTertiary,
    onTertiary = WarmOnTertiary,
    tertiaryContainer = WarmTertiaryContainer,
    onTertiaryContainer = WarmOnTertiaryContainer,
    background = WarmBackground,
    onBackground = WarmInk,
    surface = WarmSurface,
    onSurface = WarmInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmInkMuted,
    surfaceTint = WarmPrimary,
    inverseSurface = WarmDarkSurface,
    inverseOnSurface = WarmDarkInk,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    scrim = ThemeScrim,
    surfaceBright = WarmLightSurfaceBright,
    surfaceDim = WarmLightSurfaceDim,
    surfaceContainerLowest = WarmLightSurfaceContainerLowest,
    surfaceContainerLow = WarmLightSurfaceContainerLow,
    surfaceContainer = WarmLightSurfaceContainer,
    surfaceContainerHigh = WarmLightSurfaceContainerHigh,
    surfaceContainerHighest = WarmLightSurfaceContainerHighest,
    error = DangerRed,
    onError = DangerOnError,
    errorContainer = DangerContainer,
    onErrorContainer = DangerOnContainer
)

val WarmDarkScheme = darkColorScheme(
    primary = WarmPrimaryDark,
    onPrimary = WarmOnPrimaryDark,
    primaryContainer = WarmContainerDark,
    onPrimaryContainer = WarmOnContainerDark,
    inversePrimary = WarmPrimary,
    secondary = WarmSecondaryDark,
    onSecondary = WarmOnSecondaryDark,
    secondaryContainer = WarmSecondaryContainerDark,
    onSecondaryContainer = WarmOnSecondaryContainerDark,
    tertiary = WarmTertiaryDark,
    onTertiary = WarmOnTertiaryDark,
    tertiaryContainer = WarmTertiaryContainerDark,
    onTertiaryContainer = WarmOnTertiaryContainerDark,
    background = WarmDarkBackground,
    onBackground = WarmDarkInk,
    surface = WarmDarkSurface,
    onSurface = WarmDarkInk,
    surfaceVariant = WarmDarkSurfaceVariant,
    onSurfaceVariant = WarmDarkInkMuted,
    surfaceTint = WarmPrimaryDark,
    inverseSurface = WarmDarkInk,
    inverseOnSurface = WarmInk,
    outline = WarmDarkOutline,
    outlineVariant = WarmDarkOutlineVariant,
    scrim = ThemeScrim,
    surfaceBright = WarmDarkSurfaceBright,
    surfaceDim = WarmDarkSurfaceDim,
    surfaceContainerLowest = WarmDarkSurfaceContainerLowest,
    surfaceContainerLow = WarmDarkSurfaceContainerLow,
    surfaceContainer = WarmDarkSurfaceContainer,
    surfaceContainerHigh = WarmDarkSurfaceContainerHigh,
    surfaceContainerHighest = WarmDarkSurfaceContainerHighest,
    error = DangerRedDark,
    onError = DangerOnErrorDark,
    errorContainer = DangerContainerDark,
    onErrorContainer = DangerOnContainerDark
)

// Friendly, approachable rounded corners
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KasirSheetTheme(
    themePreset: AppThemePreset = AppThemePreset.MINT_SEGAR,
    darkMode: AppDarkMode = AppDarkMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (darkMode) {
        AppDarkMode.LIGHT -> false
        AppDarkMode.DARK -> true
        AppDarkMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when (themePreset) {
        AppThemePreset.MINT_SEGAR -> if (isDark) MintDarkScheme else MintLightScheme
        AppThemePreset.SENJA_HANGAT -> if (isDark) WarmDarkScheme else WarmLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
            content()
        }
    }
}

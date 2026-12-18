package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppDarkMode
import com.example.data.preferences.AppThemePreset

private val MintLightScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintOnContainer,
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
    outline = MintOutline,
    outlineVariant = MintOutlineVariant,
    error = DangerRed,
    errorContainer = DangerContainer,
    onErrorContainer = DangerOnContainer
)

private val MintDarkScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = MintOnPrimaryDark,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = MintOnContainerDark,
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
    outline = MintDarkOutline,
    outlineVariant = MintDarkSurfaceVariant
)

private val WarmLightScheme = lightColorScheme(
    primary = WarmPrimary,
    onPrimary = WarmOnPrimary,
    primaryContainer = WarmContainer,
    onPrimaryContainer = WarmOnContainer,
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
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = DangerRed,
    errorContainer = DangerContainer,
    onErrorContainer = DangerOnContainer
)

private val WarmDarkScheme = darkColorScheme(
    primary = WarmPrimaryDark,
    onPrimary = WarmOnPrimaryDark,
    primaryContainer = WarmContainerDark,
    onPrimaryContainer = WarmOnContainerDark,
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
    outline = WarmDarkOutline,
    outlineVariant = WarmDarkSurfaceVariant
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
        shapes = AppShapes,
        content = content
    )
}

package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.MintDarkScheme
import com.example.ui.theme.MintLightScheme
import com.example.ui.theme.WarmDarkScheme
import com.example.ui.theme.WarmLightScheme
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeContrastTest {

    private fun contrastRatio(a: Color, b: Color): Float {
        val l1 = max(a.luminance(), b.luminance())
        val l2 = min(a.luminance(), b.luminance())
        return (l1 + 0.05f) / (l2 + 0.05f)
    }

    private fun assertSchemeContrast(name: String, scheme: androidx.compose.material3.ColorScheme) {
        val checks = listOf(
            "onBackground/background" to (scheme.onBackground to scheme.background),
            "onSurface/surface" to (scheme.onSurface to scheme.surface),
            "onSurface/surfaceContainerLow" to (scheme.onSurface to scheme.surfaceContainerLow),
            "onSurface/surfaceContainerHigh" to (scheme.onSurface to scheme.surfaceContainerHigh),
            "onSurfaceVariant/surface" to (scheme.onSurfaceVariant to scheme.surface),
            "onPrimary/primary" to (scheme.onPrimary to scheme.primary),
            "onPrimaryContainer/primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondaryContainer/secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiaryContainer/tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
            "onError/error" to (scheme.onError to scheme.error),
            "onErrorContainer/errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
            "primary/surface" to (scheme.primary to scheme.surface)
        )
        checks.forEach { (pairName, colors) ->
            val ratio = contrastRatio(colors.first, colors.second)
            assertTrue("$name $pairName contrast too low: $ratio", ratio >= 4.2f)
        }
    }

    @Test
    fun mintAndWarmSchemesHaveReadableContrast() {
        assertSchemeContrast("MintLight", MintLightScheme)
        assertSchemeContrast("MintDark", MintDarkScheme)
        assertSchemeContrast("WarmLight", WarmLightScheme)
        assertSchemeContrast("WarmDark", WarmDarkScheme)
    }
}

package com.example.splitshare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Teal40,
    onPrimary = Color.White,
    primaryContainer = Teal90,
    onPrimaryContainer = Teal10,
    secondary = Slate40,
    onSecondary = Color.White,
    secondaryContainer = Slate90,
    onSecondaryContainer = Slate10,
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Color(0xFF2B1700),
    background = Surface99,
    onBackground = Slate10,
    surface = Surface99,
    onSurface = Slate10,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Slate30,
    outline = OutlineLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    onPrimary = Teal20,
    primaryContainer = Teal30,
    onPrimaryContainer = Teal90,
    secondary = Slate80,
    onSecondary = Slate20,
    secondaryContainer = Slate30,
    onSecondaryContainer = Slate90,
    tertiary = Amber80,
    onTertiary = Color(0xFF492900),
    tertiaryContainer = Color(0xFF693D00),
    onTertiaryContainer = Amber90,
    background = Surface10,
    onBackground = Color(0xFFDEE4E1),
    surface = Surface10,
    onSurface = Color(0xFFDEE4E1),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFBEC9C4),
    outline = OutlineDark,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val LocalSyncColors = staticCompositionLocalOf { LightSyncColors }
private val LocalIsDark = staticCompositionLocalOf { false }

/** Sync status colors for the current theme (see [com.example.splitshare.ui.components.SyncStatusBadge]). */
object SplitShareColors {
    val sync: SyncColors
        @Composable @ReadOnlyComposable get() = LocalSyncColors.current

    /** Color for a money amount: green when positive (owed to you), red when negative, neutral at zero. */
    @Composable
    @ReadOnlyComposable
    fun money(amountMinor: Long): Color = when {
        amountMinor > 0 -> if (LocalIsDark.current) PositiveDark else PositiveLight
        amountMinor < 0 -> if (LocalIsDark.current) NegativeDark else NegativeLight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun SplitShareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSyncColors provides if (darkTheme) DarkSyncColors else LightSyncColors,
        LocalIsDark provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

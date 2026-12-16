package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Unified atmospheric espresso-glass Material 3 color scheme harmonized with the
 * warm beige -> champagne -> deep espresso gradient background across every screen.
 */
private val AtmosphericColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = Color(0xFF24160D),
    primaryContainer = Color(0xFF3E291C),
    onPrimaryContainer = WarmGoldSoft,
    secondary = WarmAmberBrown,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFF2D211A),
    onSecondaryContainer = CreamWhite,
    tertiary = PureWhite,
    onTertiary = ObsidianEspresso,
    background = ObsidianEspresso,
    onBackground = PureWhite,
    surface = DarkSurfaceCard,
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF2A201A),
    onSurfaceVariant = DarkSecondaryText,
    outline = Color(0xFF564438),
    outlineVariant = Color(0x2EFFFFFF),
    error = ProhibitedRed,
    onError = PureWhite
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MuslimPlusTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = AtmosphericColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

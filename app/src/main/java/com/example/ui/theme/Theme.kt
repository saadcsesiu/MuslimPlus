package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Burgundy,
    onPrimary = PureWhite,
    primaryContainer = BurgundySoftTint,
    onPrimaryContainer = DeepBurgundy,
    secondary = DeepBurgundy,
    onSecondary = PureWhite,
    secondaryContainer = SoftCream,
    onSecondaryContainer = CharcoalBlack,
    tertiary = CharcoalBlack,
    onTertiary = PureWhite,
    background = CreamWhite,
    onBackground = CharcoalBlack,
    surface = PureWhite,
    onSurface = CharcoalBlack,
    surfaceVariant = SoftCream,
    onSurfaceVariant = SecondaryText,
    outline = CreamCardBorder,
    outlineVariant = Color(0xFFEAE3D8),
    error = ProhibitedRed,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = BurgundyRoseAccent,
    onPrimary = DeepBurgundy,
    primaryContainer = DeepBurgundy,
    onPrimaryContainer = CreamWhite,
    secondary = Burgundy,
    onSecondary = PureWhite,
    secondaryContainer = DarkCharcoal,
    onSecondaryContainer = CreamWhite,
    tertiary = CreamWhite,
    onTertiary = CharcoalBlack,
    background = DarkBackground,
    onBackground = CreamWhite,
    surface = DarkSurfaceCard,
    onSurface = CreamWhite,
    surfaceVariant = DarkCharcoal,
    onSurfaceVariant = DarkSecondaryText,
    outline = Color(0xFF363132),
    outlineVariant = Color(0xFF2B2728),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MuslimPlusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import com.example.domain.prayer.CurrentPrayerStatus

/**
 * Lightweight Compose Canvas atmospheric scenery inspired by Islamic horizons:
 * multi-stop sky gradient, celestial sun/crescent, layered mountains, and mosque + minarets silhouette.
 */
@Composable
fun PrayerSceneryArtwork(
    status: CurrentPrayerStatus,
    modifier: Modifier = Modifier
) {
    val palette = resolveSkyPalette(status)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Atmospheric Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = palette.skyColors,
                startY = 0f,
                endY = h
            )
        )

        // 2. Soft celestial glow
        val orbCenter = Offset(w * 0.80f, h * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.celestialGlow.copy(alpha = 0.42f),
                    palette.celestialGlow.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = orbCenter,
                radius = w * 0.28f
            ),
            radius = w * 0.28f,
            center = orbCenter
        )

        // 3. Crescent or Sun + subtle stars during night/dawn
        if (palette.isNightOrDawn) {
            val starPositions = listOf(
                Offset(w * 0.16f, h * 0.18f),
                Offset(w * 0.29f, h * 0.12f),
                Offset(w * 0.45f, h * 0.20f),
                Offset(w * 0.62f, h * 0.11f),
                Offset(w * 0.72f, h * 0.28f),
                Offset(w * 0.90f, h * 0.15f)
            )
            starPositions.forEachIndexed { idx, pos ->
                drawCircle(
                    color = Color.White.copy(alpha = if (idx % 2 == 0) 0.70f else 0.45f),
                    radius = if (idx % 2 == 0) 2.6f else 1.8f,
                    center = pos
                )
            }
            // Crescent moon
            drawCircle(
                color = palette.celestialCore,
                radius = w * 0.055f,
                center = orbCenter
            )
            drawCircle(
                color = palette.skyColors.first(),
                radius = w * 0.048f,
                center = Offset(orbCenter.x + w * 0.022f, orbCenter.y - w * 0.012f)
            )
        } else {
            drawCircle(
                color = palette.celestialCore.copy(alpha = 0.92f),
                radius = w * 0.052f,
                center = orbCenter
            )
        }

        // 4. Distant mountain ridge
        val backMountain = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.72f)
            quadraticTo(w * 0.18f, h * 0.56f, w * 0.38f, h * 0.69f)
            quadraticTo(w * 0.58f, h * 0.80f, w * 0.78f, h * 0.60f)
            quadraticTo(w * 0.90f, h * 0.52f, w, h * 0.65f)
            lineTo(w, h)
            close()
        }
        drawPath(backMountain, color = palette.mountainBack)

        // 5. Closer rolling hill ridge
        val frontMountain = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.80f)
            quadraticTo(w * 0.25f, h * 0.70f, w * 0.52f, h * 0.78f)
            quadraticTo(w * 0.76f, h * 0.84f, w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(frontMountain, color = palette.mountainFront)

        // 6. Mosque & Twin Minarets Silhouette on right-bottom horizon
        val mosqueBaseY = h * 0.90f
        val mx = w * 0.76f
        val mosque = Path().apply {
            // Left minaret
            moveTo(mx - w * 0.15f, h)
            lineTo(mx - w * 0.15f, mosqueBaseY - h * 0.28f)
            lineTo(mx - w * 0.135f, mosqueBaseY - h * 0.34f)
            lineTo(mx - w * 0.12f, mosqueBaseY - h * 0.28f)
            lineTo(mx - w * 0.12f, mosqueBaseY - h * 0.08f)

            // Main central dome
            lineTo(mx - w * 0.07f, mosqueBaseY - h * 0.08f)
            cubicTo(
                mx - w * 0.07f, mosqueBaseY - h * 0.23f,
                mx + w * 0.07f, mosqueBaseY - h * 0.23f,
                mx + w * 0.07f, mosqueBaseY - h * 0.08f
            )

            // Right minaret
            lineTo(mx + w * 0.12f, mosqueBaseY - h * 0.08f)
            lineTo(mx + w * 0.12f, mosqueBaseY - h * 0.28f)
            lineTo(mx + w * 0.135f, mosqueBaseY - h * 0.34f)
            lineTo(mx + w * 0.15f, mosqueBaseY - h * 0.28f)
            lineTo(mx + w * 0.15f, h)
            close()
        }
        drawPath(mosque, color = palette.mosqueSilhouette, style = Fill)

        // Central spire above main dome
        drawLine(
            color = palette.mosqueSilhouette,
            start = Offset(mx, mosqueBaseY - h * 0.20f),
            end = Offset(mx, mosqueBaseY - h * 0.26f),
            strokeWidth = 3f
        )

        // Foreground ground strip for crisp text contrast at bottom
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, palette.bottomFade),
                startY = h * 0.55f,
                endY = h
            )
        )
    }
}

private data class SkyPalette(
    val skyColors: List<Color>,
    val celestialGlow: Color,
    val celestialCore: Color,
    val mountainBack: Color,
    val mountainFront: Color,
    val mosqueSilhouette: Color,
    val bottomFade: Color,
    val isNightOrDawn: Boolean
)

private fun resolveSkyPalette(status: CurrentPrayerStatus): SkyPalette {
    if (status.isProhibitedNow) {
        return SkyPalette(
            skyColors = listOf(Color(0xFF4C1D1B), Color(0xFF92400E), Color(0xFFD97706)),
            celestialGlow = Color(0xFFFDE68A),
            celestialCore = Color(0xFFFEF3C7),
            mountainBack = Color(0xFF451A03).copy(alpha = 0.55f),
            mountainFront = Color(0xFF290F07).copy(alpha = 0.78f),
            mosqueSilhouette = Color(0xFF1F0B05),
            bottomFade = Color(0xAA1F0B05),
            isNightOrDawn = false
        )
    }

    return when (status.currentTitleBengali) {
        "ফজর", "তাহাজ্জুদ" -> SkyPalette(
            skyColors = listOf(Color(0xFF06202A), Color(0xFF0B4650), Color(0xFF1D6B62)),
            celestialGlow = Color(0xFFFDE68A),
            celestialCore = Color(0xFFFEF9C3),
            mountainBack = Color(0xFF052E2B).copy(alpha = 0.60f),
            mountainFront = Color(0xFF03201E).copy(alpha = 0.85f),
            mosqueSilhouette = Color(0xFF021715),
            bottomFade = Color(0xAA021715),
            isNightOrDawn = true
        )
        "ইশরাক ও চাশত" -> SkyPalette(
            skyColors = listOf(Color(0xFF0B4F4A), Color(0xFF157A6E), Color(0xFF49A078)),
            celestialGlow = Color(0xFFFEF08A),
            celestialCore = Color(0xFFFEF9C3),
            mountainBack = Color(0xFF064E3B).copy(alpha = 0.45f),
            mountainFront = Color(0xFF04382B).copy(alpha = 0.75f),
            mosqueSilhouette = Color(0xFF02261D),
            bottomFade = Color(0x9902261D),
            isNightOrDawn = false
        )
        "যোহর" -> SkyPalette(
            skyColors = listOf(Color(0xFF0A4D5C), Color(0xFF0E7490), Color(0xFF2A9D8F)),
            celestialGlow = Color(0xFFFEF9C3),
            celestialCore = Color(0xFFFFFFFF),
            mountainBack = Color(0xFF08424D).copy(alpha = 0.48f),
            mountainFront = Color(0xFF052E36).copy(alpha = 0.78f),
            mosqueSilhouette = Color(0xFF031F25),
            bottomFade = Color(0x99031F25),
            isNightOrDawn = false
        )
        "আসর" -> SkyPalette(
            skyColors = listOf(Color(0xFF0F3D3E), Color(0xFF285A56), Color(0xFFB67E43)),
            celestialGlow = Color(0xFFFCD34D),
            celestialCore = Color(0xFFFEF3C7),
            mountainBack = Color(0xFF1F3834).copy(alpha = 0.55f),
            mountainFront = Color(0xFF132623).copy(alpha = 0.82f),
            mosqueSilhouette = Color(0xFF0B1917),
            bottomFade = Color(0x990B1917),
            isNightOrDawn = false
        )
        "মাগরিব" -> SkyPalette(
            skyColors = listOf(Color(0xFF241B35), Color(0xFF6D324A), Color(0xFFD97742)),
            celestialGlow = Color(0xFFFDBA74),
            celestialCore = Color(0xFFFED7AA),
            mountainBack = Color(0xFF2E1529).copy(alpha = 0.60f),
            mountainFront = Color(0xFF1C0C1A).copy(alpha = 0.85f),
            mosqueSilhouette = Color(0xFF120710),
            bottomFade = Color(0xAA120710),
            isNightOrDawn = true
        )
        else -> SkyPalette( // ইশা
            skyColors = listOf(Color(0xFF041C1A), Color(0xFF063833), Color(0xFF0D5C4F)),
            celestialGlow = Color(0xFFFDE68A),
            celestialCore = Color(0xFFFEF3C7),
            mountainBack = Color(0xFF032824).copy(alpha = 0.60f),
            mountainFront = Color(0xFF021B18).copy(alpha = 0.85f),
            mosqueSilhouette = Color(0xFF011210),
            bottomFade = Color(0xAA011210),
            isNightOrDawn = true
        )
    }
}

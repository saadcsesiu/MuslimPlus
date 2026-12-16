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
 * Refined Warm Beige, Champagne Sand & Deep Espresso atmospheric scenery for the Main Prayer Card,
 * matching the translucent atmospheric sunset/desert gradient aesthetic.
 */
@Composable
fun PrayerSceneryArtwork(
    status: CurrentPrayerStatus,
    modifier: Modifier = Modifier
) {
    val palette = resolveAtmosphericSkyPalette(status)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = palette.skyColors,
                startY = 0f,
                endY = h
            )
        )

        val orbCenter = Offset(w * 0.80f, h * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.celestialGlow.copy(alpha = 0.42f),
                    palette.celestialGlow.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = orbCenter,
                radius = w * 0.30f
            ),
            radius = w * 0.30f,
            center = orbCenter
        )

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
                    color = Color(0xFFFDF7EE).copy(alpha = if (idx % 2 == 0) 0.70f else 0.42f),
                    radius = if (idx % 2 == 0) 2.5f else 1.7f,
                    center = pos
                )
            }
            drawCircle(
                color = palette.celestialCore,
                radius = w * 0.052f,
                center = orbCenter
            )
            drawCircle(
                color = palette.skyColors.first(),
                radius = w * 0.045f,
                center = Offset(orbCenter.x + w * 0.021f, orbCenter.y - w * 0.011f)
            )
        } else {
            drawCircle(
                color = palette.celestialCore.copy(alpha = 0.92f),
                radius = w * 0.048f,
                center = orbCenter
            )
        }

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

        val frontMountain = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.80f)
            quadraticTo(w * 0.25f, h * 0.70f, w * 0.52f, h * 0.78f)
            quadraticTo(w * 0.76f, h * 0.84f, w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(frontMountain, color = palette.mountainFront)

        val mosqueBaseY = h * 0.90f
        val mx = w * 0.76f
        val mosque = Path().apply {
            moveTo(mx - w * 0.15f, h)
            lineTo(mx - w * 0.15f, mosqueBaseY - h * 0.28f)
            lineTo(mx - w * 0.135f, mosqueBaseY - h * 0.34f)
            lineTo(mx - w * 0.12f, mosqueBaseY - h * 0.28f)
            lineTo(mx - w * 0.12f, mosqueBaseY - h * 0.08f)

            lineTo(mx - w * 0.07f, mosqueBaseY - h * 0.08f)
            cubicTo(
                mx - w * 0.07f, mosqueBaseY - h * 0.23f,
                mx + w * 0.07f, mosqueBaseY - h * 0.23f,
                mx + w * 0.07f, mosqueBaseY - h * 0.08f
            )

            lineTo(mx + w * 0.12f, mosqueBaseY - h * 0.08f)
            lineTo(mx + w * 0.12f, mosqueBaseY - h * 0.28f)
            lineTo(mx + w * 0.135f, mosqueBaseY - h * 0.34f)
            lineTo(mx + w * 0.15f, mosqueBaseY - h * 0.28f)
            lineTo(mx + w * 0.15f, h)
            close()
        }
        drawPath(mosque, color = palette.mosqueSilhouette, style = Fill)

        drawLine(
            color = palette.mosqueSilhouette,
            start = Offset(mx, mosqueBaseY - h * 0.20f),
            end = Offset(mx, mosqueBaseY - h * 0.26f),
            strokeWidth = 3f
        )

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, palette.bottomFade),
                startY = h * 0.50f,
                endY = h
            )
        )
    }
}

private data class AtmosphericSkyPalette(
    val skyColors: List<Color>,
    val celestialGlow: Color,
    val celestialCore: Color,
    val mountainBack: Color,
    val mountainFront: Color,
    val mosqueSilhouette: Color,
    val bottomFade: Color,
    val isNightOrDawn: Boolean
)

private fun resolveAtmosphericSkyPalette(status: CurrentPrayerStatus): AtmosphericSkyPalette {
    if (status.isProhibitedNow) {
        return AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF281312), Color(0xFF4F221C), Color(0xFF7D3A2A)),
            celestialGlow = Color(0xFFFDE68A),
            celestialCore = Color(0xFFFFF6EA),
            mountainBack = Color(0xFF2F1714).copy(alpha = 0.72f),
            mountainFront = Color(0xFF1A0E0C).copy(alpha = 0.90f),
            mosqueSilhouette = Color(0xFF110908),
            bottomFade = Color(0xCC120908),
            isNightOrDawn = false
        )
    }

    return when (status.currentTitleBengali) {
        "ফজর", "তাহাজ্জুদ" -> AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF1F1B18), Color(0xFF45362B), Color(0xFF7A5A42)),
            celestialGlow = Color(0xFFF6DEC0),
            celestialCore = Color(0xFFFFF8EE),
            mountainBack = Color(0xFF2C1F17).copy(alpha = 0.68f),
            mountainFront = Color(0xFF1B130E).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF120C09),
            bottomFade = Color(0xCC120C09),
            isNightOrDawn = true
        )
        "ইশরাক ও চাশত" -> AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF3E3A35), Color(0xFF7D6955), Color(0xFFB58C66)),
            celestialGlow = Color(0xFFFFE6C7),
            celestialCore = Color(0xFFFFF8EE),
            mountainBack = Color(0xFF433124).copy(alpha = 0.58f),
            mountainFront = Color(0xFF241912).copy(alpha = 0.86f),
            mosqueSilhouette = Color(0xFF140E0A),
            bottomFade = Color(0xC9140E0A),
            isNightOrDawn = false
        )
        "যোহর" -> AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF393734), Color(0xFF6B5D4F), Color(0xFF9C7B5C)),
            celestialGlow = Color(0xFFFFF0D8),
            celestialCore = Color(0xFFFFFFFF),
            mountainBack = Color(0xFF3A2D23).copy(alpha = 0.60f),
            mountainFront = Color(0xFF211812).copy(alpha = 0.86f),
            mosqueSilhouette = Color(0xFF120D0A),
            bottomFade = Color(0xC9120D0A),
            isNightOrDawn = false
        )
        "আসর" -> AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF312A25), Color(0xFF735640), Color(0xFFB3865F)),
            celestialGlow = Color(0xFFF9D8B0),
            celestialCore = Color(0xFFFFF7EB),
            mountainBack = Color(0xFF3B281B).copy(alpha = 0.62f),
            mountainFront = Color(0xFF211610).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF120C09),
            bottomFade = Color(0xCC120C09),
            isNightOrDawn = false
        )
        "মাগরিব" -> AtmosphericSkyPalette(
            skyColors = listOf(Color(0xFF261C16), Color(0xFF5D3B28), Color(0xFF9E6B47)),
            celestialGlow = Color(0xFFF6C694),
            celestialCore = Color(0xFFFFF4E3),
            mountainBack = Color(0xFF321E14).copy(alpha = 0.68f),
            mountainFront = Color(0xFF1B110B).copy(alpha = 0.90f),
            mosqueSilhouette = Color(0xFF100A07),
            bottomFade = Color(0xCC100A07),
            isNightOrDawn = true
        )
        else -> AtmosphericSkyPalette( // ইশা
            skyColors = listOf(Color(0xFF171310), Color(0xFF2C2019), Color(0xFF4F3829)),
            celestialGlow = Color(0xFFEBD1B0),
            celestialCore = Color(0xFFFFF7EC),
            mountainBack = Color(0xFF221813).copy(alpha = 0.66f),
            mountainFront = Color(0xFF150F0B).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF0E0A08),
            bottomFade = Color(0xCC0E0A08),
            isNightOrDawn = true
        )
    }
}

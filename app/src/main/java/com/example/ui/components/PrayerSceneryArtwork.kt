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
 * Refined Black, Charcoal & Deep Burgundy atmospheric scenery for the Main Prayer Card.
 * Matches the Cream White + Deep Burgundy + Black Gradient brand identity.
 */
@Composable
fun PrayerSceneryArtwork(
    status: CurrentPrayerStatus,
    modifier: Modifier = Modifier
) {
    val palette = resolveBurgundySkyPalette(status)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Deep Obsidian-to-Burgundy Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = palette.skyColors,
                startY = 0f,
                endY = h
            )
        )

        // 2. Subtle warm celestial glow
        val orbCenter = Offset(w * 0.80f, h * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.celestialGlow.copy(alpha = 0.34f),
                    palette.celestialGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = orbCenter,
                radius = w * 0.28f
            ),
            radius = w * 0.28f,
            center = orbCenter
        )

        // 3. Crescent or Sun + delicate stars at night/dawn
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
                    color = Color(0xFFF8F5EF).copy(alpha = if (idx % 2 == 0) 0.65f else 0.38f),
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
                color = palette.celestialCore.copy(alpha = 0.90f),
                radius = w * 0.048f,
                center = orbCenter
            )
        }

        // 4. Layered mountain ridge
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

        // 5. Mosque & Twin Minarets Silhouette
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

        // Deep charcoal ground fade for high-contrast white typography
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, palette.bottomFade),
                startY = h * 0.52f,
                endY = h
            )
        )
    }
}

private data class BurgundySkyPalette(
    val skyColors: List<Color>,
    val celestialGlow: Color,
    val celestialCore: Color,
    val mountainBack: Color,
    val mountainFront: Color,
    val mosqueSilhouette: Color,
    val bottomFade: Color,
    val isNightOrDawn: Boolean
)

private fun resolveBurgundySkyPalette(status: CurrentPrayerStatus): BurgundySkyPalette {
    if (status.isProhibitedNow) {
        return BurgundySkyPalette(
            skyColors = listOf(Color(0xFF1F0A10), Color(0xFF4D1025), Color(0xFF721C35)),
            celestialGlow = Color(0xFFFDE68A),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF2B0B15).copy(alpha = 0.72f),
            mountainFront = Color(0xFF1B080D).copy(alpha = 0.90f),
            mosqueSilhouette = Color(0xFF120609),
            bottomFade = Color(0xCC120609),
            isNightOrDawn = false
        )
    }

    return when (status.currentTitleBengali) {
        "ফজর", "তাহাজ্জুদ" -> BurgundySkyPalette(
            skyColors = listOf(Color(0xFF151515), Color(0xFF28121B), Color(0xFF4D1025)),
            celestialGlow = Color(0xFFF8F5EF),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF221319).copy(alpha = 0.65f),
            mountainFront = Color(0xFF181114).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF100D0E),
            bottomFade = Color(0xCC121011),
            isNightOrDawn = true
        )
        "ইশরাক ও চাশত" -> BurgundySkyPalette(
            skyColors = listOf(Color(0xFF191618), Color(0xFF341822), Color(0xFF5D1D31)),
            celestialGlow = Color(0xFFF8E7D2),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF26161B).copy(alpha = 0.58f),
            mountainFront = Color(0xFF1B1416).copy(alpha = 0.86f),
            mosqueSilhouette = Color(0xFF121011),
            bottomFade = Color(0xBB141213),
            isNightOrDawn = false
        )
        "যোহর" -> BurgundySkyPalette(
            skyColors = listOf(Color(0xFF151515), Color(0xFF232022), Color(0xFF3E1926)),
            celestialGlow = Color(0xFFF8F5EF),
            celestialCore = Color(0xFFFFFFFF),
            mountainBack = Color(0xFF242122).copy(alpha = 0.60f),
            mountainFront = Color(0xFF1A1819).copy(alpha = 0.86f),
            mosqueSilhouette = Color(0xFF121112),
            bottomFade = Color(0xBB151515),
            isNightOrDawn = false
        )
        "আসর" -> BurgundySkyPalette(
            skyColors = listOf(Color(0xFF151515), Color(0xFF2E171F), Color(0xFF6B2439)),
            celestialGlow = Color(0xFFF6D9B8),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF25161B).copy(alpha = 0.62f),
            mountainFront = Color(0xFF191315).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF110E0F),
            bottomFade = Color(0xBB141213),
            isNightOrDawn = false
        )
        "মাগরিব" -> BurgundySkyPalette(
            skyColors = listOf(Color(0xFF181115), Color(0xFF4D1025), Color(0xFF721C35)),
            celestialGlow = Color(0xFFF3C6A5),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF290F19).copy(alpha = 0.68f),
            mountainFront = Color(0xFF1A0B11).copy(alpha = 0.90f),
            mosqueSilhouette = Color(0xFF11080B),
            bottomFade = Color(0xCC130C0F),
            isNightOrDawn = true
        )
        else -> BurgundySkyPalette( // ইশা
            skyColors = listOf(Color(0xFF121212), Color(0xFF1E171A), Color(0xFF3B1221)),
            celestialGlow = Color(0xFFF8F5EF),
            celestialCore = Color(0xFFF8F5EF),
            mountainBack = Color(0xFF1C1618).copy(alpha = 0.65f),
            mountainFront = Color(0xFF151213).copy(alpha = 0.88f),
            mosqueSilhouette = Color(0xFF0E0C0D),
            bottomFade = Color(0xCC121212),
            isNightOrDawn = true
        )
    }
}

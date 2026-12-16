package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom vector-based Compose icons for the 7 bottom navigation tabs and feature cards.
 */

@Composable
fun HomeMosqueIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        val domePath = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.68f, h * 0.28f, w * 0.80f, h * 0.42f, w * 0.80f, h * 0.62f)
            lineTo(w * 0.80f, h * 0.86f)
            lineTo(w * 0.20f, h * 0.86f)
            lineTo(w * 0.20f, h * 0.62f)
            cubicTo(w * 0.20f, h * 0.42f, w * 0.32f, h * 0.28f, w * 0.50f, h * 0.14f)
            close()
        }

        if (filled) {
            drawPath(domePath, color = tint)
            drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = w * 0.09f,
                center = Offset(w * 0.50f, h * 0.68f)
            )
        } else {
            drawPath(
                path = domePath,
                color = tint,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.06f),
            end = Offset(w * 0.50f, h * 0.16f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.12f, h * 0.86f),
            end = Offset(w * 0.88f, h * 0.86f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun DuaCrescentIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        val leftPalm = Path().apply {
            moveTo(w * 0.14f, h * 0.52f)
            quadraticTo(w * 0.18f, h * 0.82f, w * 0.46f, h * 0.86f)
            lineTo(w * 0.46f, h * 0.58f)
            quadraticTo(w * 0.32f, h * 0.54f, w * 0.14f, h * 0.52f)
            close()
        }
        val rightPalm = Path().apply {
            moveTo(w * 0.86f, h * 0.52f)
            quadraticTo(w * 0.82f, h * 0.82f, w * 0.54f, h * 0.86f)
            lineTo(w * 0.54f, h * 0.58f)
            quadraticTo(w * 0.68f, h * 0.54f, w * 0.86f, h * 0.52f)
            close()
        }

        if (filled) {
            drawPath(leftPalm, color = tint)
            drawPath(rightPalm, color = tint)
        } else {
            drawPath(leftPalm, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightPalm, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        val sparkPath = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            quadraticTo(w * 0.53f, h * 0.25f, w * 0.64f, h * 0.28f)
            quadraticTo(w * 0.53f, h * 0.31f, w * 0.50f, h * 0.44f)
            quadraticTo(w * 0.47f, h * 0.31f, w * 0.36f, h * 0.28f)
            quadraticTo(w * 0.47f, h * 0.25f, w * 0.50f, h * 0.12f)
            close()
        }
        drawPath(sparkPath, color = tint)
    }
}

@Composable
fun FeaturesStarIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f
        val squareSize = Size(w * 0.54f, h * 0.54f)
        val topLeft = Offset((w - squareSize.width) / 2f, (h - squareSize.height) / 2f)

        if (filled) {
            drawRoundRect(
                color = tint,
                topLeft = topLeft,
                size = squareSize,
                cornerRadius = CornerRadius(w * 0.08f)
            )
            val diamond = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.90f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.90f)
                lineTo(w * 0.10f, h * 0.50f)
                close()
            }
            drawPath(diamond, color = tint.copy(alpha = 0.72f))
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.50f))
        } else {
            drawRoundRect(
                color = tint,
                topLeft = topLeft,
                size = squareSize,
                cornerRadius = CornerRadius(w * 0.08f),
                style = Stroke(width = strokeWidth)
            )
            val diamond = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.88f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.12f, h * 0.50f)
                close()
            }
            drawPath(diamond, color = tint, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
            drawCircle(color = tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.50f))
        }
    }
}

@Composable
fun HadithBookIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            quadraticTo(w * 0.30f, h * 0.18f, w * 0.12f, h * 0.26f)
            lineTo(w * 0.12f, h * 0.76f)
            quadraticTo(w * 0.30f, h * 0.68f, w * 0.50f, h * 0.78f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.28f)
            quadraticTo(w * 0.70f, h * 0.18f, w * 0.88f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.76f)
            quadraticTo(w * 0.70f, h * 0.68f, w * 0.50f, h * 0.78f)
            close()
        }

        if (filled) {
            drawPath(leftPage, color = tint)
            drawPath(rightPage, color = tint.copy(alpha = 0.85f))
            drawLine(
                color = Color.White.copy(alpha = 0.5f),
                start = Offset(w * 0.50f, h * 0.28f),
                end = Offset(w * 0.50f, h * 0.78f),
                strokeWidth = strokeWidth * 0.8f
            )
        } else {
            drawPath(leftPage, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightPage, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        drawLine(
            color = tint,
            start = Offset(w * 0.26f, h * 0.88f),
            end = Offset(w * 0.50f, h * 0.78f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.74f, h * 0.88f),
            end = Offset(w * 0.50f, h * 0.78f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun QuranMushafIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        // Open Mushaf top pages + ornamental spine
        val mushaf = Path().apply {
            moveTo(w * 0.16f, h * 0.22f)
            quadraticTo(w * 0.34f, h * 0.14f, w * 0.50f, h * 0.24f)
            quadraticTo(w * 0.66f, h * 0.14f, w * 0.84f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.72f)
            quadraticTo(w * 0.66f, h * 0.64f, w * 0.50f, h * 0.74f)
            quadraticTo(w * 0.34f, h * 0.64f, w * 0.16f, h * 0.72f)
            close()
        }

        if (filled) {
            drawPath(mushaf, color = tint)
            drawLine(
                color = Color.Black.copy(alpha = 0.30f),
                start = Offset(w * 0.50f, h * 0.24f),
                end = Offset(w * 0.50f, h * 0.74f),
                strokeWidth = strokeWidth * 0.8f
            )
        } else {
            drawPath(mushaf, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(
                color = tint,
                start = Offset(w * 0.50f, h * 0.24f),
                end = Offset(w * 0.50f, h * 0.74f),
                strokeWidth = strokeWidth * 0.8f
            )
        }
        // Decorative wooden stand cross legs below Mushaf
        drawLine(
            color = tint,
            start = Offset(w * 0.26f, h * 0.88f),
            end = Offset(w * 0.54f, h * 0.74f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.74f, h * 0.88f),
            end = Offset(w * 0.46f, h * 0.74f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun JummahMinaretIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        // Twin minarets + central Friday congregational dome
        val mainDome = Path().apply {
            moveTo(w * 0.50f, h * 0.22f)
            cubicTo(w * 0.66f, h * 0.34f, w * 0.74f, h * 0.46f, w * 0.74f, h * 0.62f)
            lineTo(w * 0.74f, h * 0.86f)
            lineTo(w * 0.26f, h * 0.86f)
            lineTo(w * 0.26f, h * 0.62f)
            cubicTo(w * 0.26f, h * 0.46f, w * 0.34f, h * 0.34f, w * 0.50f, h * 0.22f)
            close()
        }
        if (filled) {
            drawPath(mainDome, color = tint)
        } else {
            drawPath(mainDome, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        // Left & right minarets
        drawLine(tint, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.16f, h * 0.86f), strokeWidth, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.84f, h * 0.30f), Offset(w * 0.84f, h * 0.86f), strokeWidth, cap = StrokeCap.Round)
        // Small crescent finial
        drawCircle(color = tint, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.13f))
    }
}

@Composable
fun SunnahLanternIcon(
    tint: Color,
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.085f

        // Crescent & luminous Sunnah star emblem
        drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.20f), strokeWidth, cap = StrokeCap.Round)
        val lanternBody = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.70f, h * 0.36f)
            lineTo(w * 0.66f, h * 0.76f)
            lineTo(w * 0.34f, h * 0.76f)
            lineTo(w * 0.30f, h * 0.36f)
            close()
        }
        if (filled) {
            drawPath(lanternBody, color = tint)
            drawCircle(Color.Black.copy(alpha = 0.28f), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.52f))
        } else {
            drawPath(lanternBody, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(tint, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.52f))
        }
        drawLine(tint, Offset(w * 0.28f, h * 0.86f), Offset(w * 0.72f, h * 0.86f), strokeWidth, cap = StrokeCap.Round)
    }
}

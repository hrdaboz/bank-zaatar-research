package com.zaatar.researchbank.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.min

enum class Glyph {
    User, Lock, Transfer, Receipt, Statement, More, Income, Expense, Logout
}

/**
 * Original Zaatar seal drawn as vectors at runtime: a fine gold ring enclosing a hand-drawn
 * thyme sprig. It deliberately avoids stock Material icons so the visual language is unique.
 */
@Composable
fun ZaatarMark(
    modifier: Modifier = Modifier,
    ring: Color = Gold,
    leaf: Color = GoldSoft,
    accent: Color = Gold,
    backdrop: Color = Color.Transparent
) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val c = Offset(size.width / 2f, size.height / 2f)
        if (backdrop != Color.Transparent) {
            drawCircle(color = backdrop, radius = d * 0.475f, center = c)
        }
        drawCircle(
            color = ring.copy(alpha = 0.30f),
            radius = d * 0.495f,
            center = c,
            style = Stroke(width = d * 0.010f)
        )
        drawCircle(
            color = ring.copy(alpha = 0.84f),
            radius = d * 0.458f,
            center = c,
            style = Stroke(width = d * 0.017f)
        )
        drawCircle(
            color = ring.copy(alpha = 0.24f),
            radius = d * 0.425f,
            center = c,
            style = Stroke(width = d * 0.007f)
        )

        val stem = Path().apply {
            moveTo(c.x + d * 0.012f, c.y + d * 0.335f)
            cubicTo(
                c.x - d * 0.035f, c.y + d * 0.16f,
                c.x - d * 0.040f, c.y - d * 0.09f,
                c.x + d * 0.020f, c.y - d * 0.33f
            )
        }
        drawPath(
            path = stem,
            color = accent,
            style = Stroke(width = d * 0.025f, cap = StrokeCap.Round)
        )

        data class Leaf(val base: Offset, val angle: Float, val length: Float, val width: Float, val color: Color)
        val leaves = listOf(
            Leaf(Offset(c.x - d * 0.005f, c.y + d * 0.23f), 52f, d * 0.21f, d * 0.077f, accent),
            Leaf(Offset(c.x - d * 0.005f, c.y + d * 0.23f), -52f, d * 0.21f, d * 0.077f, leaf),
            Leaf(Offset(c.x - d * 0.012f, c.y + d * 0.115f), 41f, d * 0.19f, d * 0.070f, leaf),
            Leaf(Offset(c.x - d * 0.012f, c.y + d * 0.115f), -41f, d * 0.19f, d * 0.070f, accent),
            Leaf(Offset(c.x - d * 0.008f, c.y - d * 0.005f), 30f, d * 0.165f, d * 0.060f, accent),
            Leaf(Offset(c.x - d * 0.008f, c.y - d * 0.005f), -30f, d * 0.165f, d * 0.060f, leaf),
            Leaf(Offset(c.x + d * 0.012f, c.y - d * 0.095f), 4f, d * 0.175f, d * 0.060f, leaf)
        )
        leaves.forEach { spec ->
            rotate(degrees = spec.angle, pivot = spec.base) {
                val p = Path().apply {
                    moveTo(spec.base.x, spec.base.y + d * 0.006f)
                    cubicTo(
                        spec.base.x + spec.width, spec.base.y - spec.length * 0.23f,
                        spec.base.x + spec.width * 0.72f, spec.base.y - spec.length * 0.64f,
                        spec.base.x, spec.base.y - spec.length
                    )
                    cubicTo(
                        spec.base.x - spec.width * 0.72f, spec.base.y - spec.length * 0.64f,
                        spec.base.x - spec.width, spec.base.y - spec.length * 0.23f,
                        spec.base.x, spec.base.y + d * 0.006f
                    )
                    close()
                }
                drawPath(p, spec.color)
            }
        }
    }
}

/** Oversized, very low-contrast sprig used as architectural ornament on dark surfaces. */
fun DrawScope.zaatarWatermark(
    center: Offset,
    radius: Float,
    color: Color,
    rotationDegrees: Float = -24f,
    alpha: Float = 0.08f
) {
    rotate(degrees = rotationDegrees, pivot = center) {
        val c = center
        val r = radius
        val stem = Path().apply {
            moveTo(c.x, c.y + r)
            cubicTo(c.x - r * 0.22f, c.y + r * 0.35f, c.x - r * 0.12f, c.y - r * 0.28f, c.x + r * 0.18f, c.y - r * 0.9f)
        }
        drawPath(stem, color.copy(alpha = alpha), style = Stroke(width = r * 0.048f, cap = StrokeCap.Round))
        data class Leaf(val base: Offset, val angle: Float, val length: Float, val width: Float)
        val leaves = listOf(
            Leaf(Offset(c.x - r * 0.04f, c.y + r * 0.62f), 52f, r * 0.58f, r * 0.22f),
            Leaf(Offset(c.x - r * 0.04f, c.y + r * 0.62f), -52f, r * 0.58f, r * 0.22f),
            Leaf(Offset(c.x - r * 0.09f, c.y + r * 0.25f), 40f, r * 0.55f, r * 0.20f),
            Leaf(Offset(c.x - r * 0.09f, c.y + r * 0.25f), -40f, r * 0.55f, r * 0.20f),
            Leaf(Offset(c.x - r * 0.04f, c.y - r * 0.10f), 28f, r * 0.47f, r * 0.17f),
            Leaf(Offset(c.x - r * 0.04f, c.y - r * 0.10f), -28f, r * 0.47f, r * 0.17f),
            Leaf(Offset(c.x + r * 0.04f, c.y - r * 0.38f), 0f, r * 0.48f, r * 0.17f)
        )
        leaves.forEach { s ->
            rotate(s.angle, s.base) {
                val p = Path().apply {
                    moveTo(s.base.x, s.base.y + r * 0.015f)
                    cubicTo(s.base.x + s.width, s.base.y - s.length * 0.25f, s.base.x + s.width * 0.72f, s.base.y - s.length * 0.66f, s.base.x, s.base.y - s.length)
                    cubicTo(s.base.x - s.width * 0.72f, s.base.y - s.length * 0.66f, s.base.x - s.width, s.base.y - s.length * 0.25f, s.base.x, s.base.y + r * 0.015f)
                    close()
                }
                drawPath(p, color.copy(alpha = alpha))
            }
        }
    }
}

@Composable
fun LineGlyph(
    glyph: Glyph,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 1.8f
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val w = strokeWidth.dp.toPx()
        val stroke = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (glyph) {
            Glyph.User -> {
                drawCircle(color, radius = s * 0.155f, center = Offset(s * 0.5f, s * 0.32f), style = stroke)
                val shoulders = Path().apply {
                    moveTo(s * 0.17f, s * 0.82f)
                    cubicTo(s * 0.22f, s * 0.56f, s * 0.78f, s * 0.56f, s * 0.83f, s * 0.82f)
                }
                drawPath(shoulders, color, style = stroke)
            }
            Glyph.Lock -> {
                drawRoundRect(
                    color, topLeft = Offset(s * 0.25f, s * 0.43f), size = Size(s * 0.5f, s * 0.41f),
                    cornerRadius = CornerRadius(s * 0.09f), style = stroke
                )
                drawArc(
                    color, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = Offset(s * 0.31f, s * 0.12f), size = Size(s * 0.38f, s * 0.61f), style = stroke
                )
                drawCircle(color, radius = s * 0.047f, center = Offset(s * 0.5f, s * 0.62f))
                drawLine(color, Offset(s * 0.5f, s * 0.66f), Offset(s * 0.5f, s * 0.72f), strokeWidth = w, cap = StrokeCap.Round)
            }
            Glyph.Transfer -> {
                val p = Path().apply {
                    moveTo(s * 0.18f, s * 0.33f); lineTo(s * 0.82f, s * 0.33f)
                    moveTo(s * 0.69f, s * 0.20f); lineTo(s * 0.82f, s * 0.33f); lineTo(s * 0.69f, s * 0.46f)
                    moveTo(s * 0.82f, s * 0.68f); lineTo(s * 0.18f, s * 0.68f)
                    moveTo(s * 0.31f, s * 0.55f); lineTo(s * 0.18f, s * 0.68f); lineTo(s * 0.31f, s * 0.81f)
                }
                drawPath(p, color, style = stroke)
            }
            Glyph.Receipt -> {
                drawRoundRect(
                    color, topLeft = Offset(s * 0.23f, s * 0.14f), size = Size(s * 0.54f, s * 0.72f),
                    cornerRadius = CornerRadius(s * 0.08f), style = stroke
                )
                listOf(0.34f, 0.48f, 0.62f).forEachIndexed { index, y ->
                    drawLine(color, Offset(s * 0.34f, s * y), Offset(s * (if (index == 2) 0.56f else 0.66f), s * y), strokeWidth = w, cap = StrokeCap.Round)
                }
            }
            Glyph.Statement -> {
                val barWidth = s * 0.075f
                drawLine(color, Offset(s * 0.25f, s * 0.74f), Offset(s * 0.25f, s * 0.55f), strokeWidth = barWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.5f, s * 0.74f), Offset(s * 0.5f, s * 0.38f), strokeWidth = barWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.75f, s * 0.74f), Offset(s * 0.75f, s * 0.22f), strokeWidth = barWidth, cap = StrokeCap.Round)
            }
            Glyph.More -> {
                val r = s * 0.055f
                listOf(0.34f to 0.34f, 0.66f to 0.34f, 0.34f to 0.66f, 0.66f to 0.66f).forEach { (x, y) ->
                    drawCircle(color, radius = r, center = Offset(s * x, s * y), style = stroke)
                }
            }
            Glyph.Income -> {
                drawLine(color, Offset(s * 0.24f, s * 0.24f), Offset(s * 0.72f, s * 0.72f), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.72f, s * 0.72f), Offset(s * 0.42f, s * 0.72f), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.72f, s * 0.72f), Offset(s * 0.72f, s * 0.42f), strokeWidth = w, cap = StrokeCap.Round)
            }
            Glyph.Expense -> {
                drawLine(color, Offset(s * 0.24f, s * 0.72f), Offset(s * 0.72f, s * 0.24f), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.72f, s * 0.24f), Offset(s * 0.42f, s * 0.24f), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.72f, s * 0.24f), Offset(s * 0.72f, s * 0.53f), strokeWidth = w, cap = StrokeCap.Round)
            }
            Glyph.Logout -> {
                val p = Path().apply {
                    moveTo(s * 0.46f, s * 0.17f); lineTo(s * 0.23f, s * 0.17f); lineTo(s * 0.23f, s * 0.83f); lineTo(s * 0.46f, s * 0.83f)
                    moveTo(s * 0.46f, s * 0.5f); lineTo(s * 0.82f, s * 0.5f)
                    moveTo(s * 0.69f, s * 0.37f); lineTo(s * 0.82f, s * 0.5f); lineTo(s * 0.69f, s * 0.63f)
                }
                drawPath(p, color, style = stroke)
            }
        }
    }
}

@Composable
fun BrandDiamondRule(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cy = size.height / 2f
        val mid = size.width / 2f
        drawLine(color.copy(alpha = 0.45f), Offset(0f, cy), Offset(mid - 14f, cy), strokeWidth = 1f)
        drawLine(color.copy(alpha = 0.45f), Offset(mid + 14f, cy), Offset(size.width, cy), strokeWidth = 1f)
        val path = Path().apply {
            moveTo(mid, cy - 4f); lineTo(mid + 4f, cy); lineTo(mid, cy + 4f); lineTo(mid - 4f, cy); close()
        }
        drawPath(path, color)
        drawCircle(color, radius = 1.6f, center = Offset(mid - 11f, cy))
        drawCircle(color, radius = 1.6f, center = Offset(mid + 11f, cy))
    }
}

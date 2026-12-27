package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Brand800
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.LocalVolexColors

/**
 * Draws the subtle 8-pointed Rub el Hizb Islamic geometric tile pattern across a surface.
 */
fun Modifier.islamicGeometricPattern(
    strokeColor: Color,
    tileSizeDp: Dp = 76.dp,
): Modifier = this.drawBehind {
    val tile = tileSizeDp.toPx()
    if (tile <= 0f) return@drawBehind
    val stroke = Stroke(width = 1.dp.toPx())
    val cols = (size.width / tile).toInt() + 2
    val rows = (size.height / tile).toInt() + 2
    val squareSize = tile * 0.40f
    val halfSq = squareSize / 2f
    val circleR = tile * 0.10f
    val stem = tile * 0.21f

    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val ox = col * tile
            val oy = row * tile
            val cx = ox + tile / 2f
            val cy = oy + tile / 2f

            // Axis-aligned square
            drawRect(
                color = strokeColor,
                topLeft = Offset(cx - halfSq, cy - halfSq),
                size = Size(squareSize, squareSize),
                style = stroke,
            )
            // Rotated 45-degree square
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(cx - halfSq, cy - halfSq),
                    size = Size(squareSize, squareSize),
                    style = stroke,
                )
            }
            // Center circle
            drawCircle(
                color = strokeColor,
                radius = circleR,
                center = Offset(cx, cy),
                style = stroke,
            )
            // Cardinal connecting stems
            drawLine(strokeColor, Offset(ox, cy), Offset(ox + stem, cy), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(ox + tile - stem, cy), Offset(ox + tile, cy), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(cx, oy), Offset(cx, oy + stem), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(cx, oy + tile - stem), Offset(cx, oy + tile), strokeWidth = stroke.width)
        }
    }
}

/**
 * Signature Volex Islam 8-pointed star emblem.
 */
@Composable
fun VolexLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    contentDesc: String? = null,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                if (contentDesc != null) contentDescription = contentDesc
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.27f
        drawRoundRect(
            color = Brand800,
            cornerRadius = CornerRadius(radius, radius),
        )
        val sq = w * 0.42f
        val offset = (w - sq) / 2f
        val stroke = Stroke(width = w * 0.048f)
        drawRect(
            color = Gold500,
            topLeft = Offset(offset, offset),
            size = Size(sq, sq),
            style = stroke,
        )
        rotate(degrees = 45f, pivot = Offset(w / 2f, h / 2f)) {
            drawRect(
                color = Gold500,
                topLeft = Offset(offset, offset),
                size = Size(sq, sq),
                style = stroke,
            )
        }
        drawCircle(
            color = Gold400,
            radius = w * 0.08f,
            center = Offset(w / 2f, h / 2f),
        )
    }
}

@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier,
) {
    val volexColors = LocalVolexColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            val path = Path().apply {
                moveTo(size.width / 2f, 0f)
                lineTo(size.width, size.height / 2f)
                lineTo(size.width / 2f, size.height)
                lineTo(0f, size.height / 2f)
                close()
            }
            drawPath(path, color = volexColors.goldAccent)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = volexColors.goldAccent,
        )
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
) {
    val volexColors = LocalVolexColors.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerTranslate",
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            volexColors.shimmerBase,
            volexColors.shimmerHighlight,
            volexColors.shimmerBase,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 0f),
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush),
    )
}

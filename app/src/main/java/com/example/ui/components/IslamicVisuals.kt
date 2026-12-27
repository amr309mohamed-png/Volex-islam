package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Brand700
import com.example.ui.theme.Brand800
import com.example.ui.theme.Gold300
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

            drawRect(
                color = strokeColor,
                topLeft = Offset(cx - halfSq, cy - halfSq),
                size = Size(squareSize, squareSize),
                style = stroke,
            )
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(
                    color = strokeColor,
                    topLeft = Offset(cx - halfSq, cy - halfSq),
                    size = Size(squareSize, squareSize),
                    style = stroke,
                )
            }
            drawCircle(
                color = strokeColor,
                radius = circleR,
                center = Offset(cx, cy),
                style = stroke,
            )
            drawLine(strokeColor, Offset(ox, cy), Offset(ox + stem, cy), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(ox + tile - stem, cy), Offset(ox + tile, cy), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(cx, oy), Offset(cx, oy + stem), strokeWidth = stroke.width)
            drawLine(strokeColor, Offset(cx, oy + tile - stem), Offset(cx, oy + tile), strokeWidth = stroke.width)
        }
    }
}

/**
 * Draws delicate botanical palm fronds and an Islamic pointed arch (Mihrab) filigree along a card.
 */
fun Modifier.oasisBotanicalFrame(
    archColor: Color,
    palmColor: Color,
): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind

    val inset = 10.dp.toPx()
    val archPath = Path().apply {
        moveTo(inset, h * 0.36f)
        lineTo(inset, h * 0.18f)
        quadraticTo(inset, inset + 12.dp.toPx(), w * 0.5f, inset)
        quadraticTo(w - inset, inset + 12.dp.toPx(), w - inset, h * 0.18f)
        lineTo(w - inset, h * 0.36f)
    }
    drawPath(
        path = archPath,
        color = archColor,
        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
    )

    val stemStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    val leftStem = Path().apply {
        moveTo(0f, h)
        quadraticTo(w * 0.10f, h * 0.78f, w * 0.24f, h * 0.70f)
    }
    drawPath(leftStem, color = palmColor, style = stemStroke)
    for (i in 1..4) {
        val frac = i / 5f
        val bx = w * 0.24f * frac
        val by = h - (h * 0.30f * frac)
        val leaf = Path().apply {
            moveTo(bx, by)
            quadraticTo(bx + 14.dp.toPx(), by - 12.dp.toPx(), bx + 26.dp.toPx(), by - 4.dp.toPx())
        }
        drawPath(leaf, color = palmColor, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
    }

    val rightStem = Path().apply {
        moveTo(w, h)
        quadraticTo(w * 0.90f, h * 0.78f, w * 0.76f, h * 0.70f)
    }
    drawPath(rightStem, color = palmColor, style = stemStroke)
    for (i in 1..4) {
        val frac = i / 5f
        val bx = w - (w * 0.24f * frac)
        val by = h - (h * 0.30f * frac)
        val leaf = Path().apply {
            moveTo(bx, by)
            quadraticTo(bx - 14.dp.toPx(), by - 12.dp.toPx(), bx - 26.dp.toPx(), by - 4.dp.toPx())
        }
        drawPath(leaf, color = palmColor, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Full-screen atmospheric Islamic Green Oasis canvas background with subtle sage gradient
 * and Rub el Hizb geometric lattice so every screen feels immersed in the oasis.
 */
@Composable
fun OasisCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val volexColors = LocalVolexColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        volexColors.canvasGradientTop,
                        volexColors.canvasGradientBottom,
                    ),
                ),
            )
            .islamicGeometricPattern(volexColors.patternOnLight, tileSizeDp = 86.dp)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            volexColors.goldBright.copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.5f, 0f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            volexColors.oasisWater.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.92f),
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.85f, size.height * 0.92f),
                )
            },
        content = content,
    )
}

/**
 * Reusable Islamic Green Oasis section header banner styled purely with lush emerald gradients,
 * subtle Rub el Hizb geometric pattern, ambient glow, and golden Mihrab arch accents (no raster image).
 */
@Composable
fun OasisSectionBanner(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    isSunlitMood: Boolean = false,
    modifier: Modifier = Modifier,
    extraContent: @Composable (() -> Unit)? = null,
) {
    val volexColors = LocalVolexColors.current
    val gradientColors = if (isSunlitMood) {
        listOf(Brand800, Brand700, volexColors.heroMid)
    } else {
        listOf(volexColors.heroDeep, volexColors.heroMid, Brand800)
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = volexColors.heroMid,
        border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = gradientColors))
                .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 64.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Gold400.copy(alpha = if (isSunlitMood) 0.22f else 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.width * 0.58f,
                        ),
                        radius = size.width * 0.58f,
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                    )
                }
                .oasisBotanicalFrame(
                    archColor = Gold300.copy(alpha = 0.28f),
                    palmColor = Gold300.copy(alpha = 0.10f),
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            SectionEyebrow(text = eyebrow, onDark = true)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
            if (extraContent != null) {
                Spacer(modifier = Modifier.height(14.dp))
                extraContent()
            }
        }
    }
}

/**
 * Ornate 8-pointed Rub el Hizb Islamic star badge for Surah numbers and markers.
 */
@Composable
fun RubElHizbNumberBadge(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val volexColors = LocalVolexColors.current
    val starStroke = if (active) Gold300 else volexColors.goldAccent.copy(alpha = 0.75f)
    val starFill = if (active) Color.White.copy(alpha = 0.14f) else volexColors.emeraldSoftContainer
    val textColor = if (active) Gold300 else volexColors.emeraldOnSoftContainer

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sq = this.size.minDimension * 0.64f
            val topLeft = Offset((this.size.width - sq) / 2f, (this.size.height - sq) / 2f)
            val stroke = Stroke(width = 1.4.dp.toPx())
            drawRect(color = starFill, topLeft = topLeft, size = Size(sq, sq))
            drawRect(color = starStroke, topLeft = topLeft, size = Size(sq, sq), style = stroke)
            rotate(degrees = 45f, pivot = center) {
                drawRect(color = starFill, topLeft = topLeft, size = Size(sq, sq))
                drawRect(color = starStroke, topLeft = topLeft, size = Size(sq, sq), style = stroke)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = textColor,
        )
    }
}

/**
 * Delicate Islamic oasis divider with central golden diamond and flanking lines.
 */
@Composable
fun OasisOrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalVolexColors.current.mihrabGoldStroke,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val diamond = 5.dp.toPx()
        val gap = 14.dp.toPx()

        drawLine(
            color = color,
            start = Offset(0f, cy),
            end = Offset(cx - gap, cy),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = color,
            start = Offset(cx + gap, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx(),
        )
        val path = Path().apply {
            moveTo(cx, cy - diamond)
            lineTo(cx + diamond, cy)
            lineTo(cx, cy + diamond)
            lineTo(cx - diamond, cy)
            close()
        }
        drawPath(path, color = color)
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(cx - gap + 5.dp.toPx(), cy))
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(cx + gap - 5.dp.toPx(), cy))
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
    onDark: Boolean = false,
) {
    val volexColors = LocalVolexColors.current
    val accent = if (onDark) Gold300 else volexColors.goldAccent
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
            drawPath(path, color = accent)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent,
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

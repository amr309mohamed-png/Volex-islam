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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Brand700
import com.example.ui.theme.Brand800
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.LocalVolexColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * GPU-accelerated Islamic 8-pointed Rub el Hizb repeating tile pattern.
 * Pre-renders ONE single tile into an ImageBitmap inside drawWithCache and fills the entire surface
 * with a single ShaderBrush drawRect call — ~100x faster than looping Canvas draw calls every frame.
 */
fun Modifier.islamicGeometricPattern(
    strokeColor: Color,
    tileSizeDp: Dp = 76.dp,
): Modifier = this.drawWithCache {
    val tilePx = tileSizeDp.toPx().roundToInt().coerceAtLeast(32)
    val bitmap = ImageBitmap(tilePx, tilePx)
    val canvas = ComposeCanvas(bitmap)
    val tileSize = Size(tilePx.toFloat(), tilePx.toFloat())
    val drawScope = CanvasDrawScope()

    drawScope.draw(
        density = this,
        layoutDirection = LayoutDirection.Ltr,
        canvas = canvas,
        size = tileSize,
    ) {
        val tile = size.width
        val strokeW = 1.dp.toPx()
        val stroke = Stroke(width = strokeW)
        val cx = tile / 2f
        val cy = tile / 2f
        val squareSize = tile * 0.40f
        val halfSq = squareSize / 2f
        val circleR = tile * 0.10f
        val stem = tile * 0.21f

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
        drawLine(strokeColor, Offset(0f, cy), Offset(stem, cy), strokeWidth = strokeW)
        drawLine(strokeColor, Offset(tile - stem, cy), Offset(tile, cy), strokeWidth = strokeW)
        drawLine(strokeColor, Offset(cx, 0f), Offset(cx, stem), strokeWidth = strokeW)
        drawLine(strokeColor, Offset(cx, tile - stem), Offset(cx, tile), strokeWidth = strokeW)
    }

    val shaderBrush = ShaderBrush(
        ImageShader(
            image = bitmap,
            tileModeX = TileMode.Repeated,
            tileModeY = TileMode.Repeated,
        ),
    )

    onDrawBehind {
        drawRect(brush = shaderBrush)
    }
}

/**
 * Lightweight, zero-allocation cached Islamic pointed Mihrab top-arch accent.
 * Path and Stroke are computed once per size change inside drawWithCache.
 */
fun Modifier.oasisBotanicalFrame(
    archColor: Color,
    palmColor: Color = Color.Transparent,
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val inset = 10.dp.toPx()
    val stroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
    val archPath = Path().apply {
        if (w > inset * 4f && h > inset * 4f) {
            moveTo(inset, (h * 0.34f).coerceAtMost(56.dp.toPx()))
            lineTo(inset, (h * 0.16f).coerceAtMost(28.dp.toPx()))
            quadraticTo(inset, inset + 10.dp.toPx(), w * 0.5f, inset)
            quadraticTo(w - inset, inset + 10.dp.toPx(), w - inset, (h * 0.16f).coerceAtMost(28.dp.toPx()))
            lineTo(w - inset, (h * 0.34f).coerceAtMost(56.dp.toPx()))
        }
    }
    onDrawBehind {
        if (archColor.alpha > 0f) {
            drawPath(path = archPath, color = archColor, style = stroke)
        }
    }
}

/**
 * Full-screen atmospheric Islamic Green Oasis canvas background using cached GPU gradients
 * and a single-pass ShaderBrush geometric lattice.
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
            .drawWithCache {
                val bgBrush = Brush.verticalGradient(
                    colors = listOf(
                        volexColors.canvasGradientTop,
                        volexColors.canvasGradientBottom,
                    ),
                )
                val sunBrush = Brush.radialGradient(
                    colors = listOf(volexColors.goldBright.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width.coerceAtLeast(1f) * 0.85f,
                )
                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = sunBrush)
                }
            }
            .islamicGeometricPattern(volexColors.patternOnLight, tileSizeDp = 86.dp),
        content = content,
    )
}

/**
 * Reusable Islamic Green Oasis section header banner styled with cached GPU gradients,
 * single-pass geometric lattice, and cached golden Mihrab arch accent.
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

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = volexColors.heroMid,
        border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val colors = if (isSunlitMood) {
                        listOf(Brand800, Brand700, volexColors.heroMid)
                    } else {
                        listOf(volexColors.heroDeep, volexColors.heroMid, Brand800)
                    }
                    val linear = Brush.linearGradient(colors = colors)
                    val glow = Brush.radialGradient(
                        colors = listOf(
                            Gold400.copy(alpha = if (isSunlitMood) 0.22f else 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                        radius = size.width.coerceAtLeast(1f) * 0.58f,
                    )
                    onDrawBehind {
                        drawRect(brush = linear)
                        drawRect(brush = glow)
                    }
                }
                .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 64.dp)
                .oasisBotanicalFrame(archColor = Gold300.copy(alpha = 0.26f))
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
 * Ornate 8-pointed Rub el Hizb Islamic star badge using a single pre-cached star Path
 * (zero matrix rotations or per-frame allocations during LazyColumn scrolling).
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
        modifier = modifier
            .size(size)
            .drawWithCache {
                val outerR = this.size.minDimension * 0.45f
                val innerR = outerR * 0.76f
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val path = Path().apply {
                    for (i in 0 until 16) {
                        val angle = (i * 22.5) * (PI / 180.0)
                        val r = if (i % 2 == 0) outerR else innerR
                        val x = cx + (r * cos(angle)).toFloat()
                        val y = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                val stroke = Stroke(width = 1.4.dp.toPx())
                onDrawBehind {
                    drawPath(path = path, color = starFill)
                    drawPath(path = path, color = starStroke, style = stroke)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = textColor,
        )
    }
}

/**
 * Delicate cached Islamic oasis divider with central golden diamond.
 */
@Composable
fun OasisOrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalVolexColors.current.mihrabGoldStroke,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .drawWithCache {
                val cy = size.height / 2f
                val cx = size.width / 2f
                val diamond = 4.5.dp.toPx()
                val gap = 14.dp.toPx()
                val lineW = 1.dp.toPx()
                val path = Path().apply {
                    moveTo(cx, cy - diamond)
                    lineTo(cx + diamond, cy)
                    lineTo(cx, cy + diamond)
                    lineTo(cx - diamond, cy)
                    close()
                }
                onDrawBehind {
                    drawLine(color, Offset(0f, cy), Offset(cx - gap, cy), strokeWidth = lineW)
                    drawLine(color, Offset(cx + gap, cy), Offset(size.width, cy), strokeWidth = lineW)
                    drawPath(path, color = color)
                }
            },
    )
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
        Box(
            modifier = Modifier
                .size(8.dp)
                .drawWithCache {
                    val path = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(size.width / 2f, size.height)
                        lineTo(0f, size.height / 2f)
                        close()
                    }
                    onDrawBehind { drawPath(path, color = accent) }
                },
        )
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

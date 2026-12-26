package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DevotionalPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed traditional Maharashtrian devotional page background replicating
 * the golden-yellow & saffron damask wallpaper, ornate maroon corner scrollwork,
 * wavy side vine borders, and bottom floral flourish from the reference app.
 */
@Composable
fun DevotionalPageFrame(
    palette: DevotionalPalette,
    modifier: Modifier = Modifier,
    showOrnamentalBorder: Boolean = true,
    contentPaddingHorizontal: Dp = 20.dp,
    contentPaddingVertical: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.pageTop,
                        palette.pageCenter,
                        palette.pageCenter,
                        palette.pageBottom
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle saffron vignette glow around the edges for depth like the reference screenshots
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.outerFrameBottom.copy(alpha = if (palette.isDark) 0.35f else 0.32f)
                    ),
                    center = Offset(size.width / 2f, size.height * 0.45f),
                    radius = size.maxDimension * 0.72f
                )
            )

            // Repeating subtle damask floral wallpaper pattern
            drawDamaskPattern(
                color = palette.damaskColor.copy(alpha = if (palette.isDark) 0.32f else 0.25f)
            )

            if (showOrnamentalBorder) {
                drawSideVines(color = palette.borderColor.copy(alpha = 0.72f))
                drawAllCornerFiligrees(color = palette.cornerScrollColor)
                drawBottomCenterFlourish(color = palette.cornerScrollColor)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (showOrnamentalBorder) contentPaddingHorizontal else 12.dp,
                    vertical = if (showOrnamentalBorder) contentPaddingVertical else 10.dp
                ),
            content = content
        )
    }
}

private fun DrawScope.drawDamaskPattern(color: Color) {
    val cellW = 72.dp.toPx()
    val cellH = 88.dp.toPx()
    val cols = (size.width / cellW).toInt() + 2
    val rows = (size.height / cellH).toInt() + 2

    val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

    for (r in 0..rows) {
        val offsetX = if (r % 2 == 0) 0f else cellW / 2f
        for (c in -1..cols) {
            val cx = c * cellW + offsetX
            val cy = r * cellH
            drawSingleDamaskMotif(Offset(cx, cy), cellW * 0.36f, color, stroke)
        }
    }
}

private fun DrawScope.drawSingleDamaskMotif(
    center: Offset,
    radius: Float,
    color: Color,
    stroke: Stroke
) {
    // Central lotus bud
    val bud = Path().apply {
        moveTo(center.x, center.y - radius * 1.15f)
        cubicTo(
            center.x + radius * 0.45f, center.y - radius * 0.55f,
            center.x + radius * 0.4f, center.y + radius * 0.25f,
            center.x, center.y + radius * 0.55f
        )
        cubicTo(
            center.x - radius * 0.4f, center.y + radius * 0.25f,
            center.x - radius * 0.45f, center.y - radius * 0.55f,
            center.x, center.y - radius * 1.15f
        )
    }
    drawPath(bud, color = color, style = stroke)
    drawCircle(color = color.copy(alpha = color.alpha * 0.7f), radius = radius * 0.16f, center = Offset(center.x, center.y - radius * 0.25f))

    // Left and right paisley curls
    for (dir in listOf(-1f, 1f)) {
        val curl = Path().apply {
            moveTo(center.x, center.y + radius * 0.5f)
            cubicTo(
                center.x + dir * radius * 0.7f, center.y + radius * 0.35f,
                center.x + dir * radius * 0.95f, center.y - radius * 0.25f,
                center.x + dir * radius * 0.55f, center.y - radius * 0.55f
            )
            cubicTo(
                center.x + dir * radius * 0.35f, center.y - radius * 0.65f,
                center.x + dir * radius * 0.28f, center.y - radius * 0.35f,
                center.x + dir * radius * 0.45f, center.y - radius * 0.2f
            )
        }
        drawPath(curl, color = color, style = stroke)

        val baseLeaf = Path().apply {
            moveTo(center.x, center.y + radius * 0.55f)
            quadraticTo(
                center.x + dir * radius * 0.55f, center.y + radius * 0.68f,
                center.x + dir * radius * 0.72f, center.y + radius * 1.05f
            )
        }
        drawPath(baseLeaf, color = color.copy(alpha = color.alpha * 0.8f), style = stroke)
    }
}

private fun DrawScope.drawSideVines(color: Color) {
    val margin = 8.dp.toPx()
    val startY = 74.dp.toPx()
    val endY = size.height - 74.dp.toPx()
    if (endY <= startY) return

    val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    val segments = ((endY - startY) / 56.dp.toPx()).toInt().coerceAtLeast(2)
    val stepY = (endY - startY) / segments

    for (isRight in listOf(false, true)) {
        val xBase = if (isRight) size.width - margin else margin
        val sign = if (isRight) -1f else 1f
        val path = Path()
        val path2 = Path()
        path.moveTo(xBase, startY)
        path2.moveTo(xBase + sign * 3.dp.toPx(), startY)
        for (i in 0 until segments) {
            val y0 = startY + i * stepY
            val y1 = y0 + stepY / 2f
            val y2 = y0 + stepY
            val sway = if (i % 2 == 0) sign * 8.dp.toPx() else -sign * 2.dp.toPx()
            val sway2 = if (i % 2 == 0) -sign * 2.dp.toPx() else sign * 8.dp.toPx()
            path.quadraticTo(xBase + sway, y1, xBase + sign * 2.dp.toPx(), y2)
            path2.quadraticTo(xBase + sway2, y1, xBase + sign * 2.dp.toPx(), y2)

            // Tiny leaf bud at crest
            drawCircle(
                color = color.copy(alpha = color.alpha * 0.85f),
                radius = 1.8.dp.toPx(),
                center = Offset(xBase + (if (i % 2 == 0) sign * 6.dp.toPx() else sign * 5.dp.toPx()), y1)
            )
        }
        drawPath(path, color = color, style = stroke)
        drawPath(path2, color = color.copy(alpha = color.alpha * 0.65f), style = Stroke(width = 1.dp.toPx()))
    }
}

private fun DrawScope.drawAllCornerFiligrees(color: Color) {
    val s = 54.dp.toPx()
    val inset = 6.dp.toPx()

    // Top-left
    translate(inset, inset) {
        drawCornerFiligree(s, color)
    }
    // Top-right
    withTransform({
        translate(size.width - inset, inset)
        scale(-1f, 1f, pivot = Offset.Zero)
    }) {
        drawCornerFiligree(s, color)
    }
    // Bottom-left
    withTransform({
        translate(inset, size.height - inset)
        scale(1f, -1f, pivot = Offset.Zero)
    }) {
        drawCornerFiligree(s, color)
    }
    // Bottom-right
    withTransform({
        translate(size.width - inset, size.height - inset)
        scale(-1f, -1f, pivot = Offset.Zero)
    }) {
        drawCornerFiligree(s, color)
    }
}

private fun DrawScope.drawCornerFiligree(s: Float, color: Color) {
    val thick = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thin = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Outer L-arch frame
    val outer = Path().apply {
        moveTo(0f, s * 0.95f)
        cubicTo(0f, s * 0.45f, s * 0.45f, 0f, s * 0.95f, 0f)
    }
    drawPath(outer, color = color, style = thick)

    // Corner flower rosette
    val rCenter = Offset(s * 0.19f, s * 0.19f)
    for (angleDeg in 0 until 360 step 45) {
        val rad = angleDeg * (PI / 180.0)
        val px = rCenter.x + cos(rad).toFloat() * s * 0.11f
        val py = rCenter.y + sin(rad).toFloat() * s * 0.11f
        drawCircle(color = color, radius = s * 0.04f, center = Offset(px, py), style = thin)
    }
    drawCircle(color = color, radius = s * 0.04f, center = rCenter)

    // Sweeping horizontal & vertical scroll tendrils
    val hScroll = Path().apply {
        moveTo(s * 0.25f, s * 0.09f)
        cubicTo(s * 0.52f, s * 0.02f, s * 0.68f, s * 0.22f, s * 0.88f, s * 0.10f)
        quadraticTo(s * 0.96f, s * 0.05f, s * 0.92f, s * 0.18f)
    }
    drawPath(hScroll, color = color, style = thin)

    val vScroll = Path().apply {
        moveTo(s * 0.09f, s * 0.25f)
        cubicTo(s * 0.02f, s * 0.52f, s * 0.22f, s * 0.68f, s * 0.10f, s * 0.88f)
        quadraticTo(s * 0.05f, s * 0.96f, s * 0.18f, s * 0.92f)
    }
    drawPath(vScroll, color = color, style = thin)

    // Inner diagonal paisley
    val diag = Path().apply {
        moveTo(s * 0.28f, s * 0.28f)
        cubicTo(s * 0.52f, s * 0.22f, s * 0.45f, s * 0.52f, s * 0.28f, s * 0.52f)
        cubicTo(s * 0.18f, s * 0.52f, s * 0.22f, s * 0.35f, s * 0.28f, s * 0.28f)
    }
    drawPath(diag, color = color, style = thin)

    // Ornamental dots
    drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(s * 0.60f, s * 0.20f))
    drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(s * 0.20f, s * 0.60f))
    drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(s * 0.48f, s * 0.35f))
}

private fun DrawScope.drawBottomCenterFlourish(color: Color) {
    val cx = size.width / 2f
    val by = size.height - 10.dp.toPx()
    val halfW = 72.dp.toPx()
    val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)

    drawCircle(color = color, radius = 3.2.dp.toPx(), center = Offset(cx, by - 4.dp.toPx()))
    for (dir in listOf(-1f, 1f)) {
        val curve = Path().apply {
            moveTo(cx + dir * 6.dp.toPx(), by - 3.dp.toPx())
            cubicTo(
                cx + dir * halfW * 0.35f, by - 12.dp.toPx(),
                cx + dir * halfW * 0.68f, by + 2.dp.toPx(),
                cx + dir * halfW, by - 6.dp.toPx()
            )
        }
        drawPath(curve, color = color, style = stroke)
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(cx + dir * halfW, by - 6.dp.toPx()))
    }
}

/**
 * Signature ornate horizontal divider between the 6 menu items, directly inspired
 * by the reference "List of Sadhna" and "God Mahadev" screenshots:
 * double horizontal line with curled scrollwork and diamond finials at each end.
 */
@Composable
fun OrnateMenuDivider(
    palette: DevotionalPalette,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val cy = size.height / 2f
        val endMargin = 8.dp.toPx()
        val diamondW = 11.dp.toPx()
        val diamondH = 4.2.dp.toPx()
        val innerStart = endMargin + diamondW + 22.dp.toPx()
        val innerEnd = size.width - innerStart

        val thinStroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)

        // Center double line with gradient fade from red to dark ink/gold
        val lineBrush = Brush.horizontalGradient(
            colors = listOf(
                palette.dividerDark,
                palette.dividerRed,
                palette.dividerDark,
                palette.dividerRed,
                palette.dividerDark
            ),
            startX = innerStart - 22.dp.toPx(),
            endX = innerEnd + 22.dp.toPx()
        )
        drawLine(
            brush = lineBrush,
            start = Offset(endMargin + diamondW, cy - 1.5.dp.toPx()),
            end = Offset(size.width - endMargin - diamondW, cy - 1.5.dp.toPx()),
            strokeWidth = 1.4.dp.toPx()
        )
        drawLine(
            brush = lineBrush,
            start = Offset(innerStart - 8.dp.toPx(), cy + 2.dp.toPx()),
            end = Offset(innerEnd + 8.dp.toPx(), cy + 2.dp.toPx()),
            strokeWidth = 0.9.dp.toPx()
        )

        // Left & right diamond finials + double scrolls
        for (isRight in listOf(false, true)) {
            withTransform({
                if (isRight) {
                    scale(-1f, 1f, pivot = Offset(size.width / 2f, cy))
                }
            }) {
                // Diamond tip
                val diamond = Path().apply {
                    moveTo(endMargin, cy)
                    lineTo(endMargin + diamondW * 0.55f, cy - diamondH)
                    lineTo(endMargin + diamondW, cy)
                    lineTo(endMargin + diamondW * 0.55f, cy + diamondH)
                    close()
                }
                drawPath(diamond, color = palette.dividerRed)
                drawPath(diamond, color = palette.dividerDark, style = Stroke(width = 0.8.dp.toPx()))

                // Upper scroll curl
                val topCurl = Path().apply {
                    moveTo(endMargin + diamondW + 18.dp.toPx(), cy - 1.5.dp.toPx())
                    cubicTo(
                        endMargin + diamondW + 14.dp.toPx(), cy - 10.dp.toPx(),
                        endMargin + diamondW + 28.dp.toPx(), cy - 12.dp.toPx(),
                        endMargin + diamondW + 30.dp.toPx(), cy - 6.dp.toPx()
                    )
                    quadraticTo(
                        endMargin + diamondW + 30.dp.toPx(), cy - 2.5.dp.toPx(),
                        endMargin + diamondW + 25.dp.toPx(), cy - 4.dp.toPx()
                    )
                }
                drawPath(topCurl, color = palette.dividerDark, style = thinStroke)

                // Lower scroll curl
                val bottomCurl = Path().apply {
                    moveTo(endMargin + diamondW + 18.dp.toPx(), cy + 1.5.dp.toPx())
                    cubicTo(
                        endMargin + diamondW + 14.dp.toPx(), cy + 10.dp.toPx(),
                        endMargin + diamondW + 28.dp.toPx(), cy + 12.dp.toPx(),
                        endMargin + diamondW + 30.dp.toPx(), cy + 6.dp.toPx()
                    )
                    quadraticTo(
                        endMargin + diamondW + 30.dp.toPx(), cy + 2.5.dp.toPx(),
                        endMargin + diamondW + 25.dp.toPx(), cy + 4.dp.toPx()
                    )
                }
                drawPath(bottomCurl, color = palette.dividerDark, style = thinStroke)
            }
        }
    }
}

/**
 * Displays the generated traditional devotional illustration matching each section ID,
 * or the animated brass camphor flame thali for Section 5 (कापूर आरती).
 */
@Composable
fun DeityArtFrame(
    sectionId: Int,
    palette: DevotionalPalette,
    modifier: Modifier = Modifier
) {
    val frameShape = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 14.dp,
        bottomEnd = 14.dp
    )

    val drawableRes = when (sectionId) {
        1 -> R.drawable.img_ganpati_art_1797862797174
        2 -> R.drawable.img_vitthal_art_1797862796277
        3, 6 -> R.drawable.img_jiveshwar_official
        4 -> R.drawable.img_shankar_art_1797862799629
        else -> null
    }

    val isOfficialPortrait = sectionId == 3 || sectionId == 6

    Box(
        modifier = modifier
            .border(width = 3.dp, color = palette.cornerScrollColor, shape = frameShape)
            .padding(4.dp)
            .border(width = 1.2.dp, color = palette.dividerRed.copy(alpha = 0.7f), shape = frameShape)
            .clip(frameShape)
            .background(
                if (isOfficialPortrait) {
                    if (palette.isDark) Color(0xFF1F1208) else Color(0xFFFFE56B)
                } else {
                    if (palette.isDark) Color(0xFF2B1408) else Color(0xFFFFD86B)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = stringResource(R.string.cd_deity_illustration),
                contentScale = if (isOfficialPortrait) ContentScale.Fit else ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            KapurJyotIllustration(
                palette = palette,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Animated traditional brass camphor aarti thali (कापूराची ज्योत) for Section 5.
 */
@Composable
fun KapurJyotIllustration(
    palette: DevotionalPalette,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "kapur_flame")
    val flicker by infiniteTransition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_sway"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF8F00),
                    Color(0xFF7D0A00),
                    Color(0xFF3E0802)
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val baseY = size.height * 0.72f
            val r = size.minDimension * 0.42f

            // Radiant sacred aura halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF59D).copy(alpha = 0.85f),
                        Color(0xFFFFB300).copy(alpha = 0.40f),
                        Color.Transparent
                    ),
                    center = Offset(cx, baseY - r * 0.55f),
                    radius = r * 1.15f * glowPulse
                ),
                center = Offset(cx, baseY - r * 0.55f),
                radius = r * 1.15f * glowPulse
            )

            // Decorative lotus petal halo ring
            val petalCenter = Offset(cx, baseY - r * 0.55f)
            val petalStroke = Stroke(width = 1.5.dp.toPx())
            for (angle in 0 until 360 step 30) {
                val rad = angle * (PI / 180.0)
                val px = petalCenter.x + cos(rad).toFloat() * r * 0.68f
                val py = petalCenter.y + sin(rad).toFloat() * r * 0.68f
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.45f),
                    radius = r * 0.14f,
                    center = Offset(px, py),
                    style = petalStroke
                )
            }

            // Brass aarti plate (taat)
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFA86B00),
                        Color(0xFFFFD54F),
                        Color(0xFFFFECB3),
                        Color(0xFFFFB300),
                        Color(0xFF8C5200)
                    ),
                    startX = cx - r * 0.95f,
                    endX = cx + r * 0.95f
                ),
                topLeft = Offset(cx - r * 0.92f, baseY - r * 0.18f),
                size = Size(r * 1.84f, r * 0.36f)
            )
            drawOval(
                color = Color(0xFF6B3E00),
                topLeft = Offset(cx - r * 0.92f, baseY - r * 0.18f),
                size = Size(r * 1.84f, r * 0.36f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Small glowing camphor holder in center
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE082), Color(0xFFB77400))
                ),
                topLeft = Offset(cx - r * 0.38f, baseY - r * 0.16f),
                size = Size(r * 0.76f, r * 0.22f)
            )

            // White camphor cubes
            drawRoundRect(
                color = Color(0xFFFFFDE7),
                topLeft = Offset(cx - r * 0.18f, baseY - r * 0.22f),
                size = Size(r * 0.36f, r * 0.15f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
            )

            // Outer saffron flame swaying gently
            val tipX = cx + r * flicker * 1.8f
            val tipY = baseY - r * 1.15f * glowPulse
            val outerFlame = Path().apply {
                moveTo(cx, baseY - r * 0.18f)
                cubicTo(
                    cx - r * 0.36f, baseY - r * 0.36f,
                    cx - r * 0.28f, baseY - r * 0.78f,
                    tipX, tipY
                )
                cubicTo(
                    cx + r * 0.28f, baseY - r * 0.78f,
                    cx + r * 0.36f, baseY - r * 0.36f,
                    cx, baseY - r * 0.18f
                )
            }
            drawPath(
                outerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF6F00), Color(0xFFFFB300), Color(0xFFFFEE58)),
                    startY = tipY,
                    endY = baseY - r * 0.18f
                )
            )

            // Inner bright white-gold flame core
            val innerFlame = Path().apply {
                moveTo(cx, baseY - r * 0.20f)
                cubicTo(
                    cx - r * 0.16f, baseY - r * 0.34f,
                    cx - r * 0.14f, baseY - r * 0.56f,
                    cx + r * flicker, baseY - r * 0.78f * glowPulse
                )
                cubicTo(
                    cx + r * 0.14f, baseY - r * 0.56f,
                    cx + r * 0.16f, baseY - r * 0.34f,
                    cx, baseY - r * 0.20f
                )
            }
            drawPath(
                innerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFF59D)),
                    startY = baseY - r * 0.78f,
                    endY = baseY - r * 0.20f
                )
            )

            // Decorative marigold petals on left and right of thali
            for (dx in listOf(-0.62f, -0.48f, 0.48f, 0.62f)) {
                drawCircle(
                    color = if (dx < 0) Color(0xFFFF9100) else Color(0xFFE53935),
                    radius = r * 0.085f,
                    center = Offset(cx + r * dx, baseY - r * 0.01f)
                )
            }
        }
    }
}

/**
 * Tiny sacred Om-lotus circular emblem for subtle section headings.
 */
@Composable
fun SmallLotusDivider(
    palette: DevotionalPalette,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth(0.72f)
            .height(14.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        drawLine(
            color = palette.cornerScrollColor.copy(alpha = 0.65f),
            start = Offset(0f, cy),
            end = Offset(cx - 14.dp.toPx(), cy),
            strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
            color = palette.cornerScrollColor.copy(alpha = 0.65f),
            start = Offset(cx + 14.dp.toPx(), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.2.dp.toPx()
        )
        val diamond = Path().apply {
            moveTo(cx, cy - 5.dp.toPx())
            lineTo(cx + 6.dp.toPx(), cy)
            lineTo(cx, cy + 5.dp.toPx())
            lineTo(cx - 6.dp.toPx(), cy)
            close()
        }
        drawPath(diamond, color = palette.dividerRed)
        drawCircle(color = palette.cornerScrollColor, radius = 2.dp.toPx(), center = Offset(cx - 14.dp.toPx(), cy))
        drawCircle(color = palette.cornerScrollColor, radius = 2.dp.toPx(), center = Offset(cx + 14.dp.toPx(), cy))
    }
}

package io.github.artcraftandroid.procraft.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Five round petals round a little heart. */
private fun DrawScope.blossom(c: Offset, r: Float, ink: Color) {
    for (k in 0 until 5) {
        rotate(degrees = k * 72f, pivot = c) {
            drawCircle(color = ink, radius = r * 0.46f, center = Offset(c.x, c.y - r * 0.68f))
        }
    }
    drawCircle(color = ink.copy(alpha = (ink.alpha * 1.5f).coerceAtMost(1f)), radius = r * 0.22f, center = c)
}

/** A four-point sparkle with a small hollow ring beside it. */
private fun DrawScope.sparkle(c: Offset, r: Float, ink: Color) {
    drawLine(ink, Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = r * 0.42f, cap = StrokeCap.Round)
    drawLine(ink, Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = r * 0.42f, cap = StrokeCap.Round)
    drawCircle(ink, radius = r * 0.26f, center = c)
    drawCircle(
        ink.copy(alpha = ink.alpha * 0.8f),
        radius = r * 0.5f,
        center = Offset(c.x + r * 1.6f, c.y - r * 0.9f),
        style = Stroke(width = r * 0.22f),
    )
}

/** A tea leaf, tilted either way, with a vein. */
private fun DrawScope.leaf(c: Offset, r: Float, ink: Color, left: Boolean) {
    rotate(degrees = if (left) -38f else 38f, pivot = c) {
        drawOval(color = ink, topLeft = Offset(c.x - r * 0.42f, c.y - r), size = Size(r * 0.84f, r * 2f))
        drawLine(ink.copy(alpha = 0.9f), Offset(c.x, c.y - r * 0.75f), Offset(c.x, c.y + r * 0.75f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    }
}


/** The muted rainbow's six bands (rose, apricot, butter, sage, sky, lilac): low in saturation, so they read as sorbet, not a flag. */
internal val RainbowBands: List<Color> = listOf(
    Color(0xFFE8A7B4),
    Color(0xFFF0BE9B),
    Color(0xFFEBD79B),
    Color(0xFFB5D4B0),
    Color(0xFFA6C8E4),
    Color(0xFFB9AEE0),
)

/** The shape of a side-bar slider's thumb for the theme showing, inside [rect] (the plain pill's box). */
internal fun themeThumbPath(rect: Rect): Path {
    val path = Path()
    val midY = rect.center.y
    when (Pc.theme) {
        PcTheme.BLOSSOM -> {
            // a round bead
            val r = rect.height / 2f
            path.addOval(Rect(rect.center.x - r, midY - r, rect.center.x + r, midY + r))
        }
        PcTheme.BLUEBELL -> {
            // a slimmer capsule
            val h = rect.height * 0.72f
            path.addRoundRect(RoundRect(rect.left, midY - h / 2f, rect.right, midY + h / 2f, CornerRadius(h / 2f)))
        }
        PcTheme.MATCHA -> {
            // a soft oval leaf (the vein mark makes it read as a leaf, without sharp points)
            val h = rect.height * 0.86f
            path.addOval(Rect(rect.left + 1f, midY - h / 2f, rect.right - 1f, midY + h / 2f))
        }
        PcTheme.PEACH -> {
            // a soft rounded square, like a little peach-skin pillow
            val h = rect.height * 0.88f
            path.addRoundRect(RoundRect(rect.left, midY - h / 2f, rect.right, midY + h / 2f, CornerRadius(h * 0.36f)))
        }
        PcTheme.TARO -> {
            // a plump taro pearl: round, a touch wider than tall
            val h = rect.height * 0.84f
            val w = rect.width * 0.94f
            path.addOval(Rect(rect.center.x - w / 2f, midY - h / 2f, rect.center.x + w / 2f, midY + h / 2f))
        }
        PcTheme.RAINBOW -> {
            // a squashed sorbet bead: wide and soft
            val h = rect.height * 0.80f
            path.addOval(Rect(rect.left, midY - h / 2f, rect.right, midY + h / 2f))
        }
        PcTheme.YUZU -> {
            // a honey drop: a wide, soft ellipse (30x15dp in the 32x18dp thumb box)
            val h = rect.height * 0.84f
            val w = rect.width * 0.94f
            path.addOval(Rect(rect.center.x - w / 2f, midY - h / 2f, rect.center.x + w / 2f, midY + h / 2f))
        }
    }
    return path
}

/** A theme's little wash over the side-bar slider track: a blush glow, a glass shine or milk foam. */
internal fun DrawScope.themeSliderWash(path: Path) {
    val h = size.height
    val brush = when (Pc.theme) {
        PcTheme.BLOSSOM -> Brush.verticalGradient(
            0f to Color.Transparent,
            0.55f to Pc.Accent.copy(alpha = 0.10f),
            1f to Pc.Accent.copy(alpha = 0.34f),
            startY = 0f,
            endY = h,
        )
        PcTheme.BLUEBELL -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.42f),
            0.35f to Color.White.copy(alpha = 0.06f),
            0.72f to Color.Transparent,
            1f to Pc.Accent.copy(alpha = 0.26f),
            startY = 0f,
            endY = h,
        )
        PcTheme.MATCHA -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.46f),
            0.42f to Color.White.copy(alpha = 0.16f),
            0.58f to Color.Transparent,
            1f to Pc.Accent.copy(alpha = 0.30f),
            startY = 0f,
            endY = h,
        )
        PcTheme.PEACH -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.38f),
            0.45f to Color.Transparent,
            1f to Pc.Accent.copy(alpha = 0.34f),
            startY = 0f,
            endY = h,
        )
        PcTheme.TARO -> Brush.verticalGradient(
            0f to Color.Transparent,
            0.52f to Pc.Accent.copy(alpha = 0.10f),
            1f to Pc.Accent.copy(alpha = 0.34f),
            startY = 0f,
            endY = h,
        )
        // honey settling in the track: pale at the top, deepening to the foot
        PcTheme.YUZU -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.38f),
            0.45f to Pc.Accent.copy(alpha = 0.12f),
            1f to Pc.Accent.copy(alpha = 0.38f),
            startY = 0f,
            endY = h,
        )
        // the signature: the track itself is a soft column of the six muted bands, rose at the top to lilac at the foot
        PcTheme.RAINBOW -> Brush.verticalGradient(
            colors = RainbowBands.map { it.copy(alpha = if (Pc.light) 0.56f else 0.48f) },
            startY = 0f,
            endY = h,
        )
    }
    drawPath(path, brush)
}

/** Rainbow Sorbet's thumb rim: the six bands swept round the bead; other themes keep the plain accent rim (null). */
internal fun themeThumbRimBrush(rect: Rect): Brush? = when (Pc.theme) {
    PcTheme.RAINBOW -> Brush.sweepGradient(colors = RainbowBands + RainbowBands.first(), center = rect.center)
    else -> null
}

/** Rainbow Sorbet's pill behind the selected tool: a horizontal wash of the bands at [alpha]; other themes use [Pc.ToolPill] (null). */
internal fun themeToolPillBrush(alpha: Float): Brush? = when (Pc.theme) {
    PcTheme.RAINBOW -> Brush.horizontalGradient(colors = RainbowBands.map { it.copy(alpha = alpha) })
    else -> null
}

/** Rainbow Sorbet's 2dp hairline of the bands along the foot of the top bar; nothing on the other themes. */
internal fun Modifier.themeBarHairline(): Modifier = drawBehind {
    if (Pc.theme == PcTheme.RAINBOW) {
        val line = 2.dp.toPx()
        val alpha = if (Pc.light) 0.55f else 0.5f
        drawRect(
            brush = Brush.horizontalGradient(RainbowBands.map { it.copy(alpha = alpha) }, startX = 0f, endX = size.width),
            topLeft = Offset(0f, size.height - line),
            size = Size(size.width, line),
        )
    }
}

/** A little peach: a round fruit with a leaf on top. */
private fun DrawScope.peach(c: Offset, r: Float, ink: Color) {
    drawCircle(ink, radius = r * 0.72f, center = Offset(c.x, c.y + r * 0.16f))
    rotate(degrees = 38f, pivot = Offset(c.x + r * 0.2f, c.y - r * 0.55f)) {
        drawOval(
            ink.copy(alpha = (ink.alpha * 1.2f).coerceAtMost(1f)),
            topLeft = Offset(c.x + r * 0.02f, c.y - r * 1.02f),
            size = Size(r * 0.36f, r * 0.72f),
        )
    }
}

/** A little taro: a plump oval with a short sprout on top. */
private fun DrawScope.taro(c: Offset, r: Float, ink: Color) {
    drawOval(ink, topLeft = Offset(c.x - r * 0.6f, c.y - r * 0.48f), size = Size(r * 1.2f, r * 1.46f))
    rotate(degrees = 24f, pivot = Offset(c.x + r * 0.12f, c.y - r * 0.6f)) {
        drawOval(
            ink.copy(alpha = (ink.alpha * 1.15f).coerceAtMost(1f)),
            topLeft = Offset(c.x - r * 0.02f, c.y - r * 1.12f),
            size = Size(r * 0.34f, r * 0.66f),
        )
    }
}

/** Three nested arcs (rose, apricot, sky): a little rainbow. */
private fun DrawScope.rainbowArc(c: Offset, r: Float) {
    val bands = listOf(RainbowBands[0], RainbowBands[1], RainbowBands[4])
    val width = r * 0.32f
    for ((i, band) in bands.withIndex()) {
        val radius = r * (0.98f - i * 0.36f)
        val centreY = c.y + r * 0.42f
        drawArc(
            color = band,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(c.x - radius, centreY - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
    }
}

/** Honey Yuzu's thumb highlight: a small bright dot near the drop's top left, as light on honey; nothing on the other themes. */
internal fun DrawScope.themeThumbHighlight(rect: Rect) {
    if (Pc.theme != PcTheme.YUZU) return
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = rect.height * 0.09f,
        center = Offset(rect.center.x - rect.width * 0.28f, rect.center.y - rect.height * 0.18f),
    )
}

/** A yuzu slice: a rind ring with six segments and a little leaf on top. */
private fun DrawScope.yuzuSlice(c: Offset, r: Float, ink: Color) {
    val centre = Offset(c.x, c.y + r * 0.1f)
    val radius = r * 0.8f
    drawCircle(ink, radius = radius, center = centre, style = Stroke(width = r * 0.2f))
    for (k in 0 until 6) {
        rotate(degrees = k * 60f + 30f, pivot = centre) {
            drawLine(
                ink.copy(alpha = ink.alpha * 0.85f),
                Offset(centre.x, centre.y - radius * 0.18f),
                Offset(centre.x, centre.y - radius * 0.82f),
                strokeWidth = r * 0.13f,
                cap = StrokeCap.Round,
            )
        }
    }
    drawCircle(ink, radius = r * 0.13f, center = centre)
    rotate(degrees = 42f, pivot = Offset(c.x + r * 0.3f, c.y - r * 0.72f)) {
        drawOval(
            ink.copy(alpha = (ink.alpha * 1.15f).coerceAtMost(1f)),
            topLeft = Offset(c.x + r * 0.14f, c.y - r * 1.08f),
            size = Size(r * 0.32f, r * 0.64f),
        )
    }
}

/** The brush library's Favourites row mark, drawn in the current theme's motif (blossom, sparkle, leaf, peach, taro, a rainbow or a yuzu slice). */
@Composable
internal fun ThemeFavoritesIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 23.dp) {
    Canvas(modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.42f
        when (Pc.theme) {
            PcTheme.BLOSSOM -> blossom(c, r, tint)
            PcTheme.BLUEBELL -> sparkle(c, r * 0.9f, tint)
            PcTheme.MATCHA -> leaf(c, r, tint, left = true)
            PcTheme.PEACH -> peach(c, r, tint)
            PcTheme.TARO -> taro(c, r, tint)
            PcTheme.RAINBOW -> rainbowArc(c, r)
            PcTheme.YUZU -> yuzuSlice(c, r, tint)
        }
    }
}

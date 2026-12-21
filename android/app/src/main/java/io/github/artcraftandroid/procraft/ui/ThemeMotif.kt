package io.github.artcraftandroid.procraft.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        PcTheme.CARAMEL -> {
            // a little caramel cube: a squarer pillow than Peach's, corners eased
            val h = rect.height * 0.86f
            path.addRoundRect(RoundRect(rect.left, midY - h / 2f, rect.right, midY + h / 2f, CornerRadius(h * 0.28f)))
        }
        PcTheme.MINT -> {
            // a soda bubble: a clean round bead
            val r = rect.height * 0.48f
            path.addOval(Rect(rect.center.x - r, midY - r, rect.center.x + r, midY + r))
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
        PcTheme.CARAMEL -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.40f),
            0.42f to Color.Transparent,
            1f to Pc.Accent.copy(alpha = 0.34f),
            startY = 0f,
            endY = h,
        )
        PcTheme.MINT -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.46f),
            0.40f to Color.White.copy(alpha = 0.14f),
            0.56f to Color.Transparent,
            1f to Pc.Accent.copy(alpha = 0.30f),
            startY = 0f,
            endY = h,
        )
    }
    drawPath(path, brush)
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

/** Two stacked sugar cubes: a caramel's sweet. */
private fun DrawScope.caramel(c: Offset, r: Float, ink: Color) {
    drawRoundRect(
        ink,
        topLeft = Offset(c.x - r * 0.8f, c.y - r * 0.12f),
        size = Size(r * 1.6f, r * 0.96f),
        cornerRadius = CornerRadius(r * 0.3f),
    )
    drawRoundRect(
        ink.copy(alpha = ink.alpha * 0.72f),
        topLeft = Offset(c.x - r * 0.44f, c.y - r * 0.82f),
        size = Size(r * 0.88f, r * 0.64f),
        cornerRadius = CornerRadius(r * 0.22f),
    )
}

/** Two soda bubbles, one big with a glint, one small. */
private fun DrawScope.bubblePair(c: Offset, r: Float, ink: Color) {
    drawCircle(ink, radius = r * 0.62f, center = Offset(c.x - r * 0.18f, c.y + r * 0.16f))
    drawCircle(ink.copy(alpha = ink.alpha * 0.65f), radius = r * 0.3f, center = Offset(c.x + r * 0.58f, c.y - r * 0.46f))
    drawCircle(ink.copy(alpha = 0.55f), radius = r * 0.14f, center = Offset(c.x - r * 0.38f, c.y - r * 0.02f))
}

/** The brush library's Favourites row mark, drawn in the current theme's motif (blossom, sparkle, leaf, peach, taro, caramel or bubbles). */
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
            PcTheme.CARAMEL -> caramel(c, r, tint)
            PcTheme.MINT -> bubblePair(c, r, tint)
        }
    }
}

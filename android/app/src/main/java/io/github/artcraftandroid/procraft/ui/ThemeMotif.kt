package io.github.artcraftandroid.procraft.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * A faint wallpaper of the theme's own little motif behind the gallery: five-petal blossoms for
 * Soft Blossom, four-point sparkles for Bluebell, tea leaves for Matcha. Kept sparse and cheap so
 * it costs next to nothing to draw.
 */
internal fun Modifier.themeMotifBackground(): Modifier = drawBehind { drawThemeMotif() }

private fun DrawScope.drawThemeMotif() {
    val accent = Pc.Accent
    val ink = accent.copy(alpha = if (Pc.light) 0.13f else 0.11f)
    val step = 150.dp.toPx()
    val w = size.width
    val h = size.height
    var row = 0
    var y = step * 0.42f
    while (y < h + step) {
        var x = if (row % 2 == 0) step * 0.32f else step * 0.88f
        var col = 0
        while (x < w + step) {
            val c = Offset(x, y)
            when (Pc.theme) {
                PcTheme.BLOSSOM -> blossom(c, 8.5.dp.toPx(), ink)
                PcTheme.BLUEBELL -> sparkle(c, 7.5.dp.toPx(), ink)
                PcTheme.MATCHA -> leaf(c, 9.dp.toPx(), ink, (row + col) % 2 == 0)
            }
            x += step
            col++
        }
        y += step * 0.8f
        row++
    }
}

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

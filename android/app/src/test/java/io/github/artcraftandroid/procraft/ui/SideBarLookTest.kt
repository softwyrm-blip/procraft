package io.github.artcraftandroid.procraft.ui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * The side bar's look in the themes: the bars and tracks are tinted with the theme's colour, so
 * the upstream measured greys no longer hold; what must hold in every theme and look is that the
 * rim is lighter than its track, the edge darker than the bar, the thumb reads on the track, and
 * a saved value's mark shows.
 */
class SideBarLookTest {
    /** The grey (0..255) [top]'s red shows over a [under] grey. */
    private fun over(top: androidx.compose.ui.graphics.Color, under: Float): Float =
        top.red * 255f * top.alpha + under * (1f - top.alpha)

    @After
    fun dark() {
        Pc.light = false
        Pc.theme = PcTheme.BLOSSOM
    }

    @Test
    fun aSavedValuesMarkShowsOnTheTrackInEitherLook() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            for (light in listOf(false, true)) {
                Pc.light = light
                // over the white canvas, the black surround and a mid grey
                for (behind in listOf(255f, 0f, 128f)) {
                    val track = over(Pc.SliderTrack, behind)
                    val mark = over(Pc.NotchMark, track)
                    assertTrue("$theme light $light over $behind: $mark on $track", abs(mark - track) >= 12f)
                }
            }
        }
    }

    @Test
    fun eachTrackHasALighterRimAndADarkerEdgeInEitherLook() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            for (light in listOf(false, true)) {
                Pc.light = light
                val track = over(Pc.SliderTrack, 255f)
                val bar = over(Pc.SideBar, 255f)
                assertTrue("$theme light $light rim", over(Pc.SliderRim, 255f) > track + 4f)
                assertTrue("$theme light $light edge", over(Pc.SliderEdge, bar) < bar - 2f)
            }
        }
    }

    @Test
    fun theThumbIsFrostedWhiteAndGlyphsAreTheThemesTint() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            Pc.light = false
            val darkGlyph = Pc.SideGlyph.red
            // a frosted-glass thumb: white, see-through, on either look
            assertEquals(255f, Pc.SliderThumb.red * 255f, 0.5f)
            assertTrue("$theme dark thumb alpha", Pc.SliderThumb.alpha in 0.3f..0.9f)
            Pc.light = true
            assertEquals(255f, Pc.SliderThumb.red * 255f, 0.5f)
            assertTrue("$theme light thumb alpha", Pc.SliderThumb.alpha in 0.3f..0.9f)
            // the glyphs are the theme's muted tint: lighter on the dark look than the light
            assertTrue("$theme glyphs", darkGlyph > Pc.SideGlyph.red)
            // a greyed out undo or redo still shows over the light bar, fainter than the glyphs
            val disabled = over(Pc.SideGlyphDisabled, over(Pc.SideBar, 255f))
            assertTrue("$theme disabled $disabled", disabled < over(Pc.SideBar, 255f))
        }
    }

    @Test
    fun theModifySquareIsFilledWhileLitAndHollowWhileNot() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            for (light in listOf(false, true)) {
                Pc.light = light
                val lit = modifyButtonPaint(lit = true)
                val unlit = modifyButtonPaint(lit = false)
                // The state must not rest on the accent and glyph tints being distinguishable:
                // those are deliberately close in every theme, so lit fills the square instead.
                assertTrue("$theme light $light lit", lit.filled)
                assertTrue("$theme light $light unlit", !unlit.filled)
                assertEquals("$theme light $light lit colour", Pc.Accent, lit.color)
                assertEquals("$theme light $light unlit colour", Pc.SideGlyph, unlit.color)
            }
        }
    }

    @Test
    fun theLightBarsAndTracksReadOverWhite() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            Pc.light = true
            val bar = over(Pc.SideBar, 255f)
            // tinted and solid enough to read over a white canvas, with a darker hairline
            assertTrue("$theme bar $bar", bar in 200f..252f)
            assertTrue("$theme top bar ${over(Pc.Bar, 255f)}", over(Pc.Bar, 255f) in 200f..252f)
            assertTrue("$theme track ${over(Pc.SliderTrack, 255f)}", over(Pc.SliderTrack, 255f) in 180f..245f)
            assertTrue("$theme rim", over(Pc.SliderRim, 255f) > over(Pc.SliderTrack, 255f))
            assertTrue("$theme edge", over(Pc.SliderEdge, bar) < bar - 20f)
            assertEquals(0.5f, Pc.SliderEdgeWidth.value, 0f)
            assertEquals(255f, Pc.SliderThumb.red * 255f, 0f)
            assertTrue("$theme glyph", Pc.SideGlyph.red * 255f < 180f)
        }
    }

    @Test
    fun theMarkShowsOnTheTrackOverWhite() {
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            for (light in listOf(false, true)) {
                Pc.light = light
                val track = over(Pc.SliderTrack, 255f)
                val mark = over(Pc.NotchMark, track)
                assertTrue("$theme light $light: $mark on $track", abs(mark - track) >= 10f)
            }
        }
    }
}

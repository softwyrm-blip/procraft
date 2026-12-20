package io.github.artcraftandroid.procraft.ui

import androidx.compose.ui.graphics.Color
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ModesInkTest {
    /** A colour's grey (0..255), as the eye weighs its red, green and blue. */
    private fun grey(c: Color): Float = (0.299f * c.red + 0.587f * c.green + 0.114f * c.blue) * 255f

    @After
    fun dark() {
        Pc.light = false
        Pc.theme = PcTheme.BLOSSOM
    }

    @Test
    fun aKindNotChosenShowsOnItsTrackInEitherLook() {
        // in every theme: the track is themed, so its measured grey moves with the theme, but a
        // kind not chosen must still show on it, and the chosen one is white on the accent
        for (theme in PcTheme.entries) {
            Pc.theme = theme
            for (light in listOf(false, true)) {
                Pc.light = light
                val idle = abs(grey(modesInk(chosen = false)) - grey(ModesFill))
                assertTrue("$theme light $light: $idle", idle >= 100f)
                assertEquals(Color.White, modesInk(chosen = true))
            }
            // the dark look's track is a mid grey with white kinds on it; the light look's is
            // near the theme's paper, with dark kinds (white there showed nothing at all)
            Pc.light = false
            assertEquals(Color.White, modesInk(chosen = false))
            assertTrue("$theme dark track ${grey(ModesFill)}", grey(ModesFill) in 100f..150f)
            Pc.light = true
            assertTrue("$theme light ink ${grey(modesInk(chosen = false))}", grey(modesInk(chosen = false)) < 100f)
            assertTrue("$theme light track ${grey(ModesFill)}", grey(ModesFill) > 220f)
        }
    }
}

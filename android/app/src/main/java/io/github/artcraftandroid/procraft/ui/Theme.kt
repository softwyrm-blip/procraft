package io.github.artcraftandroid.procraft.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.artcraftandroid.procraft.core.InterfacePart
import io.github.artcraftandroid.procraft.core.interfacePartsFit

/** The interface's colour theme: Soft Blossom (rose), Bluebell (blue), Matcha (green), Peach Oolong (peach), Taro Milk (taro), Rainbow Sorbet (rainbow) or Honey Yuzu (yuzu), switched in Prefs › Theme. */
enum class PcTheme(val key: String) {
    BLOSSOM("blossom"),
    BLUEBELL("bluebell"),
    MATCHA("matcha"),
    PEACH("peach"),
    TARO("taro"),
    RAINBOW("rainbow"),
    YUZU("yuzu");

    companion object {
        // "caramel" and "mint" were themes of their own until the owner dropped them (caramel sat
        // too close to Peach Oolong, mint to Matcha): a device still holding one lands on the
        // nearest look rather than the default rose
        fun of(key: String?): PcTheme = entries.firstOrNull { it.key == key } ?: when (key) {
            "caramel" -> PEACH
            "mint" -> MATCHA
            else -> BLOSSOM
        }
    }
}

/** Interface colours and sizes. Sizes in dp equal the measured points. */
object Pc {
    /** The light interface (Prefs) is on: panels and bars go light grey with dark text. */
    var light by mutableStateOf(false)

    /** The colour theme, as picked in Prefs › Theme (Soft Blossom until one is picked). */
    var theme by mutableStateOf(PcTheme.BLOSSOM)

    /** The accent of the theme showing: rose for Soft Blossom, sea-salt blue for Bluebell, sage green for Matcha, and each later theme's own tint. */
    private val ThemeAccent: Color
        get() = when (theme) {
            PcTheme.BLOSSOM -> if (light) Color(0xFFC25D77) else Color(0xFFDD7189)
            PcTheme.BLUEBELL -> if (light) Color(0xFF4A7EC0) else Color(0xFF6694CE)
            PcTheme.MATCHA -> if (light) Color(0xFF4F8160) else Color(0xFF66A072)
            PcTheme.PEACH -> if (light) Color(0xFFB5653E) else Color(0xFFCB8155)
            PcTheme.TARO -> if (light) Color(0xFF7A5AA8) else Color(0xFFA284D3)
            PcTheme.RAINBOW -> if (light) Color(0xFF6F79B8) else Color(0xFF828DD0)
            PcTheme.YUZU -> if (light) Color(0xFF96690A) else Color(0xFFB57F1F)
        }

    /** A channel of [colour] (0xRRGGBB) at [shift]. */
    private fun channel(colour: Long, shift: Int): Int = ((colour shr shift) and 0xFF).toInt()

    /** [low] to [high] (0xRRGGBB) [t] of the way along. */
    private fun mixed(low: Long, high: Long, t: Float): Int {
        val r = (channel(low, 16) + (channel(high, 16) - channel(low, 16)) * t).toInt().coerceIn(0, 255)
        val g = (channel(low, 8) + (channel(high, 8) - channel(low, 8)) * t).toInt().coerceIn(0, 255)
        val b = (channel(low, 0) + (channel(high, 0) - channel(low, 0)) * t).toInt().coerceIn(0, 255)
        return (r shl 16) or (g shl 8) or b
    }

    /**
     * [value] (0xAARRGGBB) as the theme shows it: the interface's blues become the theme's accent,
     * other colours that say something (danger red, and the like) stay as they are, and the greys
     * are laid on the theme's own ramp, from its ink to its paper, keeping their alpha.
     */
    /**
     * Colours already worked out for the theme and look showing: the getters run on every frame
     * and every row, and the mapping is worth doing once each, not again for each read.
     */
    private val themedCache = java.util.concurrent.ConcurrentHashMap<Long, Color>()

    private fun themed(value: Long): Color = themed(value, light)

    private fun themed(value: Long, asLight: Boolean): Color {
        val flags = theme.ordinal.toLong() or (if (asLight) 8L else 0L) or (if (light) 16L else 0L)
        val key = (flags shl 32) or (value and 0xFFFFFFFFL)
        return themedCache[key] ?: themedNow(value, asLight).also { themedCache[key] = it }
    }

    private fun themedNow(value: Long, asLight: Boolean): Color {
        val a = ((value ushr 24) and 0xFF).toInt()
        val r = ((value shr 16) and 0xFF).toInt()
        val g = ((value shr 8) and 0xFF).toInt()
        val b = (value and 0xFF).toInt()
        val high = maxOf(r, g, b)
        val low = minOf(r, g, b)
        if (high - low > 24) {
            // the interface's blues, and the theme's accent in their place
            if (b >= r && b >= g) return ThemeAccent.copy(alpha = a / 255f)
            return Color(value)
        }
        val grey = (r * 299 + g * 587 + b * 114) / 1000
        val t = if (asLight) {
            ((grey - 0x22).toFloat() / (0xF2 - 0x22)).coerceIn(0f, 1f)
        } else {
            ((grey - 0x1C).toFloat() / (0xED - 0x1C)).coerceIn(0f, 1f)
        }
        // light papers are tinted, not white: a white panel over a white canvas had no edge
        val mapped = when (theme) {
            PcTheme.BLOSSOM ->
                if (asLight) mixed(0x4A3340, 0xF9EBEF, t) else mixed(0x1F1526, 0xF8ECF2, t)
            PcTheme.BLUEBELL ->
                if (asLight) mixed(0x2E3B55, 0xE3F0FD, t) else mixed(0x14202F, 0xEEF5FD, t)
            PcTheme.MATCHA ->
                if (asLight) mixed(0x33453A, 0xEDF6E8, t) else mixed(0x16211B, 0xEFF7EC, t)
            PcTheme.PEACH ->
                if (asLight) mixed(0x4A3228, 0xFBEDE3, t) else mixed(0x241814, 0xFBF0E6, t)
            PcTheme.TARO ->
                if (asLight) mixed(0x40334A, 0xF7EEF8, t) else mixed(0x1B1524, 0xF1EAF6, t)
            PcTheme.RAINBOW ->
                if (asLight) mixed(0x453F54, 0xFBF5F2, t) else mixed(0x201C2B, 0xF3EEF5, t)
            PcTheme.YUZU ->
                if (asLight) mixed(0x4A3B22, 0xFCF6E3, t) else mixed(0x241A0E, 0xF7EED6, t)
        }
        return Color((a.toLong() shl 24) or mapped.toLong())
    }

    /** A colour for the interface as it is now: [dark], or [light] when the light interface is on, in the theme's colours. */
    fun pick(dark: Long, light: Long): Color = themed(if (this.light) light else dark)

    /** [dark] or [light] as given, without the theme's neutral ramp or accent mapping (for colours picked by hand). */
    private fun fixed(dark: Long, light: Long): Color = Color(if (this.light) light else dark)

    val Panel: Color get() = pick(0xF7262626, 0xF7E6E6E6)
    val Row: Color get() = pick(0xFF303030, 0xFFD8D8D8)

    /** A plugin has the colour panel's Classic show a triangle in place of its square. */
    var colourTriangle by mutableStateOf(false)

    /** A plugin has the colour panel's sliders step one unit at a tap on either end. */
    var colourSteps by mutableStateOf(false)

    /** A plugin has the colour panel's swatch show the colour as the panel opened beside the colour now. */
    var colourBefore by mutableStateOf(false)

    /** A picker plugin's Classic square, while one is on: its picture, and where touches land and the knob sits. */
    var picker by mutableStateOf<ClassicPicker?>(null)

    /** How big each part of the interface shows next to the rest of it, as a plugin says (1: as the rest), in [InterfacePart]'s order. */
    var partScales by mutableStateOf(List(InterfacePart.entries.size) { 1f })

    /** How big [part] shows next to the rest of the interface. */
    fun partScale(part: InterfacePart): Float =
        (heldPart?.takeIf { it.first == part }?.second ?: glidingParts?.getOrNull(part.ordinal))?.coerceAtMost(partMost(part)) ?: partLaidOut(part)

    /** How big [part] is laid out next to the rest: as it shows, but while a slider sizing it is dragged or it is on its way there ([PartScaled]). */
    fun partLaidOut(part: InterfacePart): Float = partScales.getOrElse(part.ordinal) { 1f }.coerceAtMost(partMost(part))

    /**
     * How big each part may show for all of it to fit the window, in [InterfacePart]'s order; [Float.MAX_VALUE] where
     * there is room for whatever is asked. Set by the canvas screen ([partsFit]).
     */
    var partMosts by mutableStateOf(List(InterfacePart.entries.size) { Float.MAX_VALUE })

    private fun partMost(part: InterfacePart): Float = partMosts.getOrElse(part.ordinal) { Float.MAX_VALUE }

    /** [partMosts] in a window [width] by [height] of the interface, itself shown [size] times as big as measured. */
    fun partsFit(width: Dp, height: Dp, size: Float): List<Float> =
        interfacePartsFit(width.value, height.value, barDrop.value, NarrowBars.last().needs.value, size, partScales)

    /** How big the interface is drawn while a slider that sizes it is dragged (see [LiveSlideRow]); null otherwise. */
    var heldSize by mutableStateOf<Float?>(null)

    /** What [heldSize] was as its slider was let go, until the interface is laid out at it (a frame or two). */
    var sizeLetGo: Float? = null

    /** How big the interface is drawn on its way to a size a plugin's switch gave it ([InterfaceGlide]); null once there. */
    var glidingSize by mutableStateOf<Float?>(null)

    /** How big each part shows next to the rest of the interface on the same way; null once there. */
    var glidingParts by mutableStateOf<List<Float>?>(null)

    /** How big the interface is drawn while that isn't as it is laid out: by a slider, or on its way; null otherwise. */
    val drawnSize: Float? get() = heldSize ?: glidingSize

    /** The sizes set next are there at once: a slider already shows them, or was sent back to its start. */
    var sizesAtOnce = false

    /** The part of the interface a slider is sizing as it is dragged, and how big it shows. */
    var heldPart by mutableStateOf<Pair<InterfacePart, Float>?>(null)

    /**
     * How far the top bar's buttons sit below the window's top to clear a cutout over them (a
     * camera's: see [Cutouts]); its glass reaches up over the cutout. Set by the canvas screen.
     */
    var barDrop by mutableStateOf(0.dp)

    /**
     * How far in from its edge the side bar stands to clear a cutout beside it (see [Cutouts]). Set
     * by the canvas screen.
     */
    var sideBarShift by mutableStateOf(0.dp)

    /** How far down the top bar reaches, as it shows: what hangs from it hangs from there. */
    val barShown: Dp get() = barDrop + BarHeight * partScale(InterfacePart.TOP_BAR)

    /** How far in from its edge the side bar reaches, as it shows: what keeps clear of it keeps clear of that. */
    val sideBarShown: Dp get() = sideBarShift + SideBarWidth * partScale(InterfacePart.SIDE_BAR)

    /** A plugin has the floating colour window show Classic's picker alone: no title or mode icons. */
    var floatingPickerOnly by mutableStateOf(false)

    /** Plugins' menus with choices for Classic's corner, while any has: a button there opens them. */
    var classicMenu by mutableStateOf<ClassicMenu?>(null)

    /** The panels a plugin lets be torn off into windows of their own. */
    var floatingPanels by mutableStateOf(emptySet<io.github.artcraftandroid.procraft.core.FloatingPanel>())

    /** The notices that show, as the plugins say: one of something done may not; one of something gone wrong always does. */
    var noticesShown by mutableStateOf(io.github.artcraftandroid.procraft.core.NoticeKind.entries.toSet())

    /** The accent a plugin gives the interface, if one does: drawn in place of the interface's blues. */
    var accentGiven by mutableStateOf<Color?>(null)

    /** [blue], one of the interface's own blues, or the accent a plugin gives in its place (its alpha kept). */
    fun tinted(blue: Color): Color = accentGiven?.copy(alpha = blue.alpha)
        ?: if (blue.blue > blue.red && blue.blue >= blue.green) ThemeAccent.copy(alpha = blue.alpha) else blue

    /** The accent [plugins] give, if any. */
    fun accentOf(plugins: io.github.artcraftandroid.procraft.core.Plugins): Color? =
        plugins.accentColour()?.let { Color(0xFF000000L or it.toLong()) }

    val RowSelected: Color get() = tinted(Color(0xFF0076FD))
    val Accent: Color get() = tinted(Color(0xFF0076FD))

    /** The current layer's row: a clear tint of the theme (strong enough to spot at a glance), with matching ink. */
    val SelectedRow: Color get() = when (theme) {
        PcTheme.BLOSSOM -> fixed(0xFF683C55, 0xFFEAA4BA)
        PcTheme.BLUEBELL -> fixed(0xFF35538A, 0xFF95B8E4)
        PcTheme.MATCHA -> fixed(0xFF355A42, 0xFF86B980)
        PcTheme.PEACH -> fixed(0xFF75472C, 0xFFEAA67D)
        PcTheme.TARO -> fixed(0xFF4E3B70, 0xFFC3A8E6)
        PcTheme.RAINBOW -> fixed(0xFF4A4480, 0xFFABB9E6)
        PcTheme.YUZU -> fixed(0xFF6B551F, 0xFFD9B356)
    }

    /** A picked (not current) layer's row: a lighter tint of the same family, so both read apart from plain rows. */
    val PickedRow: Color get() = when (theme) {
        PcTheme.BLOSSOM -> fixed(0xFF573146, 0xFFEFBACB)
        PcTheme.BLUEBELL -> fixed(0xFF2A4066, 0xFFAFC9EA)
        PcTheme.MATCHA -> fixed(0xFF2A4535, 0xFFA2C99E)
        PcTheme.PEACH -> fixed(0xFF5C3925, 0xFFEFBC9D)
        PcTheme.TARO -> fixed(0xFF3E2F5C, 0xFFD3BDEB)
        PcTheme.RAINBOW -> fixed(0xFF3F3A68, 0xFFC7D1F0)
        PcTheme.YUZU -> fixed(0xFF57451F, 0xFFE6C87C)
    }

    /** Text and glyphs on [SelectedRow] and [PickedRow]. */
    val SelectedRowInk: Color get() = when (theme) {
        PcTheme.BLOSSOM -> fixed(0xFFFBD9E4, 0xFF5A1F38)
        PcTheme.BLUEBELL -> fixed(0xFFDCEBFF, 0xFF14305A)
        PcTheme.MATCHA -> fixed(0xFFD9F0D6, 0xFF184024)
        PcTheme.PEACH -> fixed(0xFFFFE2CD, 0xFF5A2A10)
        PcTheme.TARO -> fixed(0xFFEADCFA, 0xFF2E1F52)
        PcTheme.RAINBOW -> fixed(0xFFE6E4FF, 0xFF232C55)
        PcTheme.YUZU -> fixed(0xFFF7EED6, 0xFF4A3208)
    }

    /** The bar at the left of the selected layer row: a soft vertical rainbow for Rainbow Sorbet, the accent for the rest. */
    val SelectionMarkBrush: Brush? get() = if (theme == PcTheme.RAINBOW) Brush.verticalGradient(colors = RainbowBands) else null
    val Text: Color get() = pick(0xFFFFFFFF, 0xFF222222)
    val TextDim: Color get() = pick(0x99FFFFFF, 0x99000000)
    val Disabled: Color get() = pick(0x4DFFFFFF, 0x4D000000)
    val Divider: Color get() = pick(0x26FFFFFF, 0x1F000000)
    val Surround: Color get() = themed(0xFF1C1C1C, asLight = false)

    // the bar across the top of the canvas
    /** Translucent: #333333 over white, as the bar measures. */
    // light, see-through enough to read 226 over the light surround and 235 over white
    val Bar: Color get() = if (light) when (theme) {
        PcTheme.BLOSSOM -> Color(0xE6F4E3E8)
        PcTheme.BLUEBELL -> Color(0xE6D7E6F6)
        // Matcha: a lighter, more see-through tea glass
        PcTheme.MATCHA -> Color(0xD9DCEAD6)
        PcTheme.PEACH -> Color(0xE6F5E1D5)
        PcTheme.TARO -> Color(0xE6EFE6F8)
        PcTheme.RAINBOW -> Color(0xE6F3ECEF)
        PcTheme.YUZU -> Color(0xE6F8EFD2)
    } else themed(if (theme == PcTheme.MATCHA) 0xD91C1C1C else 0xE61C1C1C, asLight = false)
    val BarText: Color get() = pick(0xFFAAAAAA, 0xFF3B3B3B)
    // the tools' glyphs: a muted tint of the theme's own accent, so the row reads as one family
    val BarGlyph: Color get() = when (theme) {
        PcTheme.BLOSSOM -> fixed(0xFFD9B6C0, 0xFF8F5E6D)
        PcTheme.BLUEBELL -> fixed(0xFFA9C3E3, 0xFF5E7CA3)
        PcTheme.MATCHA -> fixed(0xFFB4D0B8, 0xFF5F8068)
        PcTheme.PEACH -> fixed(0xFFE3C0AA, 0xFF9A6548)
        PcTheme.TARO -> fixed(0xFFA48CC4, 0xFF8A6FA8)
        PcTheme.RAINBOW -> fixed(0xFF9B93B4, 0xFF857C9B)
        PcTheme.YUZU -> fixed(0xFFD8C08A, 0xFF7A6742)
    }
    val BarGlyphSelected: Color get() = tinted(Color(0xFF0076FD))
    val ActionDisc: Color get() = pick(0xFF141414, 0xFFEDEDED)
    val ActionGlyph: Color get() = BarGlyph
    val ColorRing: Color get() = when (theme) {
        PcTheme.BLOSSOM -> fixed(0xFFE3B6C3, 0xFFBC7C90)
        PcTheme.BLUEBELL -> fixed(0xFFB2CBEA, 0xFF6F93C6)
        PcTheme.MATCHA -> fixed(0xFFBBD5BE, 0xFF6A9474)
        PcTheme.PEACH -> fixed(0xFFF2C9A9, 0xFFC28258)
        PcTheme.TARO -> fixed(0xFFB79AE0, 0xFF9B7CC4)
        PcTheme.RAINBOW -> fixed(0xFFA8AEDC, 0xFF8E96C8)
        PcTheme.YUZU -> fixed(0xFFE8C877, 0xFFB08A3E)
    }
    val BarHeight = 44.dp
    val BarMargin = 40.dp
    val BarButtonWidth = 44.dp
    val BarButtonHeight = 38.dp
    val GalleryWidth = 58.dp
    val ActionDiscSize = 32.dp
    val ColorDot = 31.dp

    // the panels hanging from the top bar
    val PopoverFill: Color get() = pick(0xFF383838, 0xFFE6E6E6)
    /** A panel's own material over the canvas: what is behind it shows through, blurred. */
    val PopoverFrost: Color get() = pick(0xDE1E1E1E, 0xFFE6E6E6)
    /**
     * The gallery's popovers: their glass as it shows over the gallery's dark (nothing blurs what
     * is behind them there, and unblurred it shows through too sharply).
     */
    val GalleryPopover: Color get() = pick(0xFF212121, 0xFFE6E6E6)
    val PopoverShadow: Color get() = pick(0x38000000, 0x24000000)
    val PopoverShadowRadius = 51.dp
    val PopoverCorner = 35.dp
    val PopoverGap = 12.dp
    val ArrowHeight = 12.dp
    val ArrowShift = 2.dp
    val PanelTitle: Color get() = pick(0xFFC7C7C7, 0xFF393939)
    val PanelGlyph: Color get() = pick(0xFFC8C8C8, 0xFF393939)
    val ChevronDisc: Color get() = pick(0xFF4C4C4C, 0xFFCFCFCF)
    val ChevronGlyph: Color get() = pick(0xFF2E2E2E, 0xFFE6E6E6)
    // a little white over the panel, so they follow its frosting
    val LayerRow: Color get() = pick(0x0DFFFFFF, 0xFFD8D8D8)
    val BackgroundRow: Color get() = pick(0x0DFFFFFF, 0xFFD8D8D8)
    val CheckFill: Color get() = pick(0xFFC7C7C7, 0xFF575757)
    val ThumbBackground: Color get() = pick(0xFF4F4F4F, 0xFFC8C8C8)
    /** A text layer's glyph on its thumbnail. */
    val TextLayerGlyph: Color get() = pick(0xFFB8B8B8, 0xFF000000)
    // the brush library is glass like the other panels: the sets on the panel's own frost, the
    // brushes a shade darker, the set cells a little lighter (measured over white and over the
    // dark surround: 58 / 31, 52 / 26, 64 / 42)
    val SetColumn: Color get() = pick(0x00000000, 0xFFE6E6E6)
    val SetCell: Color get() = pick(0x2E5B5B5B, 0xFFD7D7D7)
    val BrushColumn: Color get() = pick(0x26000000, 0xFFE0E0E0)
    val Grabber: Color get() = pick(0x7AC6C6C6, 0xFFB0B0B0)
    val SwatchEdge: Color get() = pick(0xFF5A5A5A, 0xFFC0C0C0)
    /** The colour model's button left of the colour panel's swatches. */
    val ModelButton: Color get() = pick(0xFF3A3A3A, 0xFFDCDCDC)
    val SaturationGrey = Color(0xFF7F7F7F)
    val ClearText: Color get() = pick(0xFFB5B5B5, 0xFF4A4A4A)
    val EmptySwatch: Color get() = pick(0xFF2A2A2A, 0xFFD9D9D9)
    val ValueGroup: Color get() = pick(0xFF434343, 0xFFD5D5D5)
    val HexRow: Color get() = pick(0xFF414141, 0xFFD8D8D8)
    val HexField: Color get() = pick(0xFF4B4B4B, 0xFFCFCFCF)
    val MenuFill: Color get() = pick(0xFF5A5C5B, 0xFFF0F0F0)
    /** A menu's words: white, black on the light interface's menus. */
    val MenuInk: Color get() = pick(0xFFFFFFFF, 0xFF000000)
    /** The small frosted menus: over the canvas what is behind shows through, blurred. */
    val GlassMenu: Color get() = pick(0xCF313135, 0xFAF0F0F0)
    /** A small menu over a panel: the panel can't show through blurred, so it is nearly solid, grey. */
    val GlassMenuOverPanel: Color get() = pick(0xFA222222, 0xFAF0F0F0)
    val GlassMenuEdge: Color get() = pick(0x24FFFFFF, 0x14000000)
    val RadioRing: Color get() = pick(0xFF606060, 0xFFB0B0B0)
    val MenuDanger: Color get() = pick(0xFFE84F51, 0xFFD93A3D)
    val MenuLine: Color get() = pick(0x33FFFFFF, 0x26000000)
    val MenuDisabled: Color get() = pick(0x66FFFFFF, 0x66000000)
    val SliderRest: Color get() = pick(0xFF5A5A5A, 0xFFBEBEBE)
    val EmptySlot: Color get() = pick(0xFF555555, 0xFFC8C8C8)
    // a dark wash on the panel's glass (26 over the dark surround, 44 over white)
    val ActionsGroup: Color get() = pick(0x420C0C0C, 0xFFE8E8E8)
    // a faint lightening of whatever the glass shows (+5 over the dark surround, +8 over white)
    val ActionsSeparator: Color get() = pick(0x06FFFFFF, 0xFFE2E2E2)
    /** An Actions row's text: dimmer than the panel's title (#a8a8a8 against #c7c7c7). */
    val ActionsRow: Color get() = pick(0xFFA8A8A8, 0xFF393939)
    val ActionsDisabled: Color get() = pick(0xFF5E5E5E, 0xFFABABAB)
    val TabIdle: Color get() = pick(0xFFA3A3A3, 0xFF404040)
    val SwitchOff: Color get() = pick(0xFF747377, 0xFFA9A8AC)
    val MessageBar: Color get() = pick(0xFF606060, 0xFFD0D0D0)
    val MessageText: Color get() = pick(0xFFB5B5B5, 0xFF3B3B3B)
    val LoupeEdge = Color(0xFF808080)
    val SlideLabel: Color get() = pick(0xFFC1C1C1, 0xFF3D3D3D)
    val SlideValue: Color get() = pick(0xFFEDEDED, 0xFF3D3D3D)
    val SlideTrack: Color get() = pick(0xFF414141, 0xFFBEBEBE)
    val SwitchFixed: Color get() = pick(0xFF404040, 0xFFD2D2D2)
    val SwitchFixedKnob: Color get() = pick(0xFF525252, 0xFFE9E9E9)

    /** The centre of tool button [index] (0 is the colour button, counting leftwards), from the bar's right edge. */
    fun toolCentreFromRight(index: Int, barWidth: Dp): Dp {
        val fit = barFit(barWidth)
        return fit.margin + fit.button / 2 + (fit.button + fit.toolGap) * index
    }

    /** The centre of action button [index] (0 is actions, counting rightwards), from the bar's left edge. */
    fun actionCentre(index: Int, barWidth: Dp): Dp {
        val fit = barFit(barWidth)
        return fit.margin + GalleryWidth + fit.actionGap + fit.button / 2 + (fit.button + fit.actionGap) * index
    }

    // the gallery; light, near white with dark grey inks and a frosted white capsule
    val GalleryBackground: Color get() = pick(0xFF212121, 0xFFF0F0F0)
    val GalleryTitle: Color get() = pick(0xFFF0F0F0, 0xFF3C3C3C)
    val GalleryText: Color get() = pick(0xFFAAAAAA, 0xFF595959)
    val GallerySize: Color get() = pick(0xFF666666, 0xFF6A6A6A)
    val Capsule: Color get() = if (light) Color(0xF5FFFFFF) else themed(0xFF1C1C1C, asLight = false)
    val CapsuleEdge: Color get() = pick(0xFF393939, 0x0F000000)
    val LightPanel: Color get() = themed(0xFFD5D5D5, asLight = true)
    val LightText: Color get() = themed(0xFF393939, asLight = true)
    val LightRowStrong: Color get() = themed(0xFFE1E1E1, asLight = true)
    val LightRow: Color get() = themed(0xFFDEDEDE, asLight = true)
    val LightSeparator: Color get() = themed(0xFFD2D2D2, asLight = true)
    val LightChip: Color get() = themed(0xFFD6D6D6, asLight = true)

    // the side bar
    // the bar and the tracks translucent, each straight over what is behind (#2d2d2d and #676767
    // over white; light 235 and 244); the thumbs opaque (#a6a6a6 over white and over the dark
    // surround alike; white on the light look), each with a soft shadow a point below it
    // light: the bar and the tracks tinted with the theme's colour and more solid, so that they
    // still read over a bright canvas (a blue one washed the old pale glass out)
    val SideBar: Color get() = if (light) when (theme) {
        PcTheme.BLOSSOM -> Color(0xF0F4E2E8)
        PcTheme.BLUEBELL -> Color(0xF0D9E7F7)
        PcTheme.MATCHA -> Color(0xF0E4F1E2)
        PcTheme.PEACH -> Color(0xF0F7E5DA)
        PcTheme.TARO -> Color(0xF0EFE4F8)
        PcTheme.RAINBOW -> Color(0xF0F3ECEF)
        PcTheme.YUZU -> Color(0xF0F7EBC8)
    } else themed(0xE7171717, asLight = false)
    val SliderTrack: Color get() {
        val base = if (light) when (theme) {
            PcTheme.BLOSSOM -> Color(0xF2E7C5D0)
            PcTheme.BLUEBELL -> Color(0xF2BCD4EF)
            PcTheme.MATCHA -> Color(0xF2C3DABE)
            PcTheme.PEACH -> Color(0xF2EBC8B4)
            PcTheme.TARO -> Color(0xF2DCCFEE)
            PcTheme.RAINBOW -> Color(0xF2E7DFEC)
            PcTheme.YUZU -> Color(0xF2EAD9A8)
        } else themed(0xC93E3E3E, asLight = false)
        return trackLook(base, sliderLook)
    }

    /** The app's own [track] as [look] says: its colour, and how opaque it is, each its own where the look leaves it. */
    private fun trackLook(track: Color, look: io.github.artcraftandroid.procraft.core.SliderLook): Color {
        val alpha = look.trackOpacity ?: track.alpha
        return look.trackColour?.let { Color(0xFF000000 or it.toLong()).copy(alpha = alpha) } ?: if (look.trackOpacity == null) track else track.copy(alpha = alpha)
    }

    /** How the side bar's slider tracks look as a plugin says (their opacity, whether what is behind is frosted, and their colour). */
    var sliderLook by mutableStateOf(io.github.artcraftandroid.procraft.core.SliderLook(null, null, null))
    // a lighter rim round each track, more of what is behind showing through it (#5a5a5a over the
    // dark surround, #969696 over white; light 249 over white)
    val SliderRim: Color get() = if (light) Color(0xE6FFFFFF) else themed(0xB96E6E6E, asLight = false)
    val SliderRimWidth = 0.8.dp
    // a hairline round each track's window in the bar, a little darker than the bar (38 against
    // the dark bar's 45 over white, about 220 against the light bar's 235)
    val SliderEdge: Color get() = if (light) when (theme) {
        PcTheme.BLOSSOM -> Color(0x334A3340)
        PcTheme.BLUEBELL -> Color(0x332E3B55)
        PcTheme.MATCHA -> Color(0x3333453A)
        PcTheme.PEACH -> Color(0x334A3228)
        PcTheme.TARO -> Color(0x3340334A)
        PcTheme.RAINBOW -> Color(0x33453F54)
        PcTheme.YUZU -> Color(0x334A3B22)
    } else themed(0x28000000, asLight = false)
    val SliderEdgeWidth = 0.5.dp
    // a frosted-glass thumb: translucent white with an accent rim, so it stays soft yet visible on any track
    val SliderThumb: Color get() = if (light) Color(0xA8FFFFFF) else Color(0x80FFFFFF)
    val SliderThumbRim: Color get() = Accent.copy(alpha = if (light) 0.55f else 0.65f)
    /**
     * A value saved on a slider (a notch): a short bar across the track, mid grey and see-through
     * on either look, so that it shows on the dark track and the light one (119 over the dark
     * track's 103 and 162 over the light one's 244, over white).
     */
    val NotchMark = Color(0xB3808080)
    // the modify outline and undo and redo: light, the dark look's grey turned over (105 and
    // about 204 over the light bar)
    val SideGlyph: Color get() = BarGlyph
    val SideGlyphDisabled: Color get() = pick(0x1AFFFFFF, 0x22000000)
    val SideBarWidth = 51.dp
    val SideBarHeight = 519.dp
    // each theme has its own silhouette: Soft Blossom softest, Bluebell crispest, Matcha roundest
    val SideBarCorner: Dp get() = when (theme) {
        PcTheme.BLOSSOM -> 23.dp
        PcTheme.BLUEBELL -> 18.dp
        PcTheme.MATCHA -> 26.dp
        PcTheme.PEACH -> 22.dp
        PcTheme.TARO -> 24.dp
        PcTheme.RAINBOW -> 24.dp
        PcTheme.YUZU -> 23.dp
    }
    val SliderWidth = 40.dp
    val SliderHeight = 170.dp
    val SliderCorner: Dp get() = when (theme) {
        PcTheme.BLOSSOM -> 15.dp
        PcTheme.BLUEBELL -> 11.dp
        PcTheme.MATCHA -> 17.dp
        PcTheme.PEACH -> 14.dp
        PcTheme.TARO -> 16.dp
        PcTheme.RAINBOW -> 17.dp
        PcTheme.YUZU -> 15.dp
    }

    /** The soft pill behind a selected tool button: the theme's accent, light enough to keep the glyph clear. */
    val ToolPill: Color get() = Accent.copy(alpha = if (light) 0.16f else 0.24f)

    /** The selected tool's pill corner: rounder for Blossom, squarer for Bluebell. */
    val ToolPillCorner: Dp get() = when (theme) {
        PcTheme.BLOSSOM -> 19.dp
        PcTheme.BLUEBELL -> 10.dp
        PcTheme.MATCHA -> 16.dp
        PcTheme.PEACH -> 13.dp
        PcTheme.TARO -> 15.dp
        PcTheme.RAINBOW -> 16.dp
        PcTheme.YUZU -> 15.dp
    }
    val ThumbWidth = 32.dp
    val ThumbHeight = 18.dp
    val ThumbInset = 4.dp
    val ModifySize = 22.5.dp
    val ModifyStroke = 2.4.dp
    val ModifyCorner = 6.dp

    /**
     * The gaps between the tool buttons and between the action buttons for a bar [width] wide:
     * the room left after both margins picks one of five steps.
     */
    private fun barGaps(width: Dp): Pair<Dp, Dp> {
        val room = width - BarMargin * 2
        return when {
            room < 435.dp -> 2.dp to 4.dp
            room < 530.dp -> 8.dp to 14.dp
            room < 625.dp -> 26.dp to 14.dp
            room < 730.dp -> 8.dp to 14.dp
            else -> 26.dp to 14.dp
        }
    }

    /** The top bar's spacing: its margins, the gaps between its tool and action buttons, and how wide those are. */
    data class BarFit(val margin: Dp, val toolGap: Dp, val actionGap: Dp, val button: Dp) {
        /** The width it takes for the bar's two ends not to meet: Gallery and four actions, five tools. */
        val needs: Dp get() = margin * 2 + GalleryWidth + (button + actionGap) * 4 + button * 5 + toolGap * 4
    }

    /** Tighter and tighter, for windows too narrow for the measured steps. */
    private val NarrowBars = listOf(
        BarFit(BarMargin, 8.dp, 14.dp, BarButtonWidth),
        BarFit(BarMargin, 2.dp, 4.dp, BarButtonWidth),
        BarFit(16.dp, 2.dp, 4.dp, BarButtonWidth),
        BarFit(8.dp, 0.dp, 0.dp, BarButtonWidth),
        BarFit(8.dp, 0.dp, 0.dp, 36.dp),
        BarFit(4.dp, 0.dp, 0.dp, 32.dp),
        // a phone a little narrower than 360 (its display size made larger): the buttons' glyphs
        // drawn smaller with them, so the tools never cover Selection and Transform
        BarFit(4.dp, 0.dp, 0.dp, 28.dp),
        BarFit(2.dp, 0.dp, 0.dp, 26.dp),
        // the interface sized up on a phone
        BarFit(2.dp, 0.dp, 0.dp, 22.dp),
    )

    /** How much smaller than drawn a top bar button [width] wide draws its glyph: none down to 32. */
    fun barGlyphScale(width: Dp): Float = (width / 32.dp).coerceAtMost(1f)

    /**
     * The spacing of a top bar [width] wide: the measured step for that width, or where its two
     * ends would run into each other (a narrow window, as in split screen) the first of
     * [NarrowBars] that keeps them apart.
     */
    fun barFit(width: Dp): BarFit {
        val (tool, action) = barGaps(width)
        val measured = BarFit(BarMargin, tool, action, BarButtonWidth)
        return if (measured.needs <= width) measured else NarrowBars.firstOrNull { it.needs <= width } ?: NarrowBars.last()
    }

}

/**
 * The open canvas's colour space: its colours (0xRRGGBB values) are Display P3 numbers or sRGB
 * ones. The window is in wide colour, so P3 colours show as they are.
 */
object CanvasSpace {
    var p3 by mutableStateOf(false)
        private set

    /**
     * How the canvas shows a colour of its own, when not as its numbers say: as a CMYK canvas's
     * press prints it, or an imported profile's colour in Display P3.
     */
    private var shown by mutableStateOf<((Int) -> Int)?>(null)
    private val seen = HashMap<Int, Int>()
    private val displayP3 by lazy { android.graphics.ColorSpace.get(android.graphics.ColorSpace.Named.DISPLAY_P3) }

    /** The canvas's colours are Display P3 numbers (else sRGB), shown through [shown] if given. */
    fun set(p3: Boolean, shown: ((Int) -> Int)? = null) {
        seen.clear()
        this.p3 = p3
        this.shown = shown
    }

    /** A canvas colour, in the canvas's space. */
    fun color(rgb: Int): Color {
        val f = shown
        val c = if (f == null) rgb else seen.getOrPut(rgb) { f(rgb) }
        return if (p3) {
            Color(((c shr 16) and 0xFF) / 255f, ((c shr 8) and 0xFF) / 255f, (c and 0xFF) / 255f, 1f, androidx.compose.ui.graphics.colorspace.ColorSpaces.DisplayP3)
        } else {
            Color(0xFF000000 or c.toLong())
        }
    }

    /** [bitmap], of the canvas's colours, marked with the canvas's space (before Android 10, a copy so marked). */
    fun tag(bitmap: android.graphics.Bitmap): android.graphics.Bitmap {
        if (!p3) return bitmap
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            bitmap.setColorSpace(displayP3)
            return bitmap
        }
        // a bitmap's space can't be changed before Android 10: its pixels go into one made in it
        val config = bitmap.config ?: android.graphics.Bitmap.Config.ARGB_8888
        val tagged = android.graphics.Bitmap.createBitmap(bitmap.width, bitmap.height, config, true, displayP3)
        val pixels = java.nio.ByteBuffer.allocate(bitmap.byteCount)
        bitmap.copyPixelsToBuffer(pixels)
        pixels.rewind()
        tagged.copyPixelsFromBuffer(pixels)
        return tagged
    }

    /**
     * The colour (0xRRGGBB) of [bitmap]'s pixel at [x], [y] as its numbers say, in the space it is
     * marked with: a canvas colour, for a picture marked by [tag]. Bitmap.getPixel gives it in sRGB:
     * a Display P3 picture's colours were picked as other numbers, other colours (discord).
     */
    fun pixel(bitmap: android.graphics.Bitmap, x: Int, y: Int): Int {
        val one = android.graphics.Bitmap.createBitmap(bitmap, x, y, 1, 1)
        if (one.config != android.graphics.Bitmap.Config.ARGB_8888) return bitmap.getPixel(x, y) and 0xFFFFFF
        val px = java.nio.ByteBuffer.allocate(4)
        one.copyPixelsToBuffer(px)
        val a = px.get(3).toInt() and 0xFF
        if (a == 0) return 0
        // (premultiplied, unless the picture says not)
        val c = { k: Int ->
            val v = px.get(k).toInt() and 0xFF
            if (one.isPremultiplied) ((v * 255 + a / 2) / a).coerceAtMost(255) else v
        }
        return (c(0) shl 16) or (c(1) shl 8) or c(2)
    }
}

/**
 * A picker plugin's Classic square: [pick] gives the saturation and brightness at a point and [point] where they sit
 * (points 0..1 across and down); [picture] draws it for a hue, a side in pixels, premultiplied RGBA (none if it
 * couldn't be drawn: its plugin goes off). If it picks the hue too, on a ring of its own: [hue] gives the hue a touch
 * starting at a point picks (none where it picks saturation and brightness), and [huePoint] where a hue's knob sits
 * (none while the hue slider has the hue).
 */
class ClassicPicker(
    val pick: (Float, Float) -> List<Float>?,
    val point: (Float, Float) -> List<Float>?,
    val picture: (Float, Int) -> ByteArray?,
    val hue: (Float, Float) -> Float? = { _, _ -> null },
    val huePoint: (Float) -> List<Float>? = { null },
)

/** Plugins' menus at Classic's corner: their [choices] (each its icon, words and whether it stands now), and [choose], which picks one by its key. */
class ClassicMenu(
    val choices: List<io.github.artcraftandroid.procraft.core.PluginChoice>,
    val choose: (String) -> Unit,
)

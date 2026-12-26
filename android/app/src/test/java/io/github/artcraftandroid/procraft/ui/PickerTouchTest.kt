package io.github.artcraftandroid.procraft.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PickerTouchTest {
    /** A double-tap's snap holds while the second touch stays put, so releasing keeps the snapped colour. */
    @Test
    fun aDoubleTapSnapHoldsWhileTheTouchStaysPut() {
        assertTrue(discSnapHolds(snapped = true, dragged = 0f, touchSlop = 18f))
        assertTrue(discSnapHolds(snapped = true, dragged = 18f, touchSlop = 18f))
    }

    /** Dragging past the slop lets go of the snap: a pen landing again after dropping out mid-drag follows the pen. */
    @Test
    fun draggingLetsGoOfTheSnap() {
        assertFalse(discSnapHolds(snapped = true, dragged = 18.1f, touchSlop = 18f))
        assertFalse(discSnapHolds(snapped = true, dragged = 200f, touchSlop = 18f))
        // no snap to hold in the first place
        assertFalse(discSnapHolds(snapped = false, dragged = 0f, touchSlop = 18f))
    }

    /** A brief, still touch arms the snap; a long-held or dragged one does not. */
    @Test
    fun onlyABriefStillTouchArmsTheSnap() {
        assertTrue(discTapArmsSnap(durationMs = 80, moved = false, doubleTapTimeoutMs = 300))
        assertTrue(discTapArmsSnap(durationMs = 300, moved = false, doubleTapTimeoutMs = 300))
        // a pen held on the disc in a slow drag, then dropping out, is no tap
        assertFalse(discTapArmsSnap(durationMs = 900, moved = false, doubleTapTimeoutMs = 300))
        assertFalse(discTapArmsSnap(durationMs = 80, moved = true, doubleTapTimeoutMs = 300))
    }

    /** A deliberate double-tap — brief first tap, real gap, near it — snaps. */
    @Test
    fun aDeliberateDoubleTapSnaps() {
        assertTrue(
            discDoubleTapSnaps(gapMs = 120, distance = 10f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
        assertTrue(
            discDoubleTapSnaps(gapMs = 300, distance = 36f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
    }

    /** A pen reconnecting at once after dropping out is no double-tap, however near it lands. */
    @Test
    fun anInstantReconnectIsNoDoubleTap() {
        assertFalse(
            discDoubleTapSnaps(gapMs = 0, distance = 2f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
        assertFalse(
            discDoubleTapSnaps(gapMs = 50, distance = 2f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
        // nor is a slow second tap, or one landing far from the first
        assertFalse(
            discDoubleTapSnaps(gapMs = 301, distance = 2f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
        assertFalse(
            discDoubleTapSnaps(gapMs = 120, distance = 37f, touchSlop = 18f, minGapMs = 50, doubleTapTimeoutMs = 300),
        )
    }

    /** A second finger merely landing is no pinch, however it sits; the colour is not put back. */
    @Test
    fun aSecondFingerLandingIsNoPinch() {
        assertFalse(discPinchConfirmed(startSpread = 300f, spread = 300f, touchSlop = 18f))
        assertFalse(discPinchConfirmed(startSpread = 300f, spread = 318f, touchSlop = 18f))
        assertFalse(discPinchConfirmed(startSpread = 300f, spread = 282f, touchSlop = 18f))
    }

    /** The spread really changing, either way, is a pinch. */
    @Test
    fun aSpreadThatReallyChangesIsAPinch() {
        assertTrue(discPinchConfirmed(startSpread = 300f, spread = 318.1f, touchSlop = 18f))
        assertTrue(discPinchConfirmed(startSpread = 300f, spread = 281.9f, touchSlop = 18f))
        assertTrue(discPinchConfirmed(startSpread = 120f, spread = 400f, touchSlop = 18f))
    }
}

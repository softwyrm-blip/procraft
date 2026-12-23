package io.github.artcraftandroid.procraft.ui

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange

/**
 * How far from its square's middle a disc picker takes a touch (pixels): to the ring's outer edge ([ringOuter]), as it
 * shows pinched ([zoom]: the ring shrinks a little past the disc's own size), or as far as the disc grown over it
 * reaches ([discEdge]).
 */
internal fun pickerReach(ringOuter: Float, discEdge: Float, zoom: Float): Float = maxOf(ringOuter * minOf(zoom, 1f), discEdge)

/**
 * Whether a disc picker's double-tap snap still holds: it does while the second touch stays within
 * [touchSlop] (pixels) of where it landed, so a deliberate double-tap-and-release keeps the snapped
 * colour. Dragging further lets go of the snap and the pick follows the touch again — a pen that
 * drops out mid-drag and lands again at once reads as a double-tap, and its pick must not stay
 * stuck on the snapped place while the pen drags on.
 */
internal fun discSnapHolds(snapped: Boolean, dragged: Float, touchSlop: Float): Boolean =
    snapped && dragged <= touchSlop

/**
 * Whether two fingers on a disc picker are a pinch yet: their spread has changed by more than
 * [touchSlop] (pixels) from [startSpread] (the spread when the second finger landed). A second
 * finger merely landing — a palm's edge, a stray touch — is not a pinch, and must not put the
 * colour back to what it was before the drag.
 */
internal fun discPinchConfirmed(startSpread: Float, spread: Float, touchSlop: Float): Boolean =
    kotlin.math.abs(spread - startSpread) > touchSlop

/**
 * A disc picker's first touch, if it lands within [reach] (pixels) of its square's middle: the ring's or the disc's,
 * taken. One further out, in the square's corners round the ring, is left to the list the picker lies in, so a drag
 * from there scrolls it, and none comes back. On a short screen (a phone) the panel's list scrolls and is mostly the
 * disc: the square took every touch, and a scroll could start only from a few points beside it.
 */
internal suspend fun AwaitPointerEventScope.awaitPickerDown(reach: Float): PointerInputChange? {
    val down = awaitFirstDown()
    val centre = Offset(size.width / 2f, size.height / 2f)
    if ((down.position - centre).getDistance() > reach) return null
    down.consume()
    return down
}

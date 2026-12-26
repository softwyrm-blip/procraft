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
 * The shortest gap (milliseconds) between a disc tap lifting and the next touch landing that can
 * still be a deliberate double-tap. A pen that drops out mid-drag and reconnects does so almost
 * at once; a hand lifting and tapping again takes longer. Android's own double-tap minimum is
 * 40ms, so this floors it a little higher and still leaves a fast deliberate double-tap room.
 */
internal const val DISC_DOUBLE_TAP_MIN_GAP_MS = 50L

/**
 * Whether a touch on a disc picker counts as the first tap of a possible double-tap: it stayed
 * within the touch slop ([moved] false) and it was brief. A slow drag that happens to stay near
 * where it landed — or a pen held on the disc before it drops out — is no tap, however still it
 * was, so its lift must not arm the snap for the touch that follows.
 */
internal fun discTapArmsSnap(durationMs: Long, moved: Boolean, doubleTapTimeoutMs: Long): Boolean =
    !moved && durationMs in 0..doubleTapTimeoutMs

/**
 * Whether this touch is the second tap of a deliberate double-tap on a disc picker, snapping the
 * colour: it landed near the first tap ([distance] within twice the touch slop) after a real
 * lift-and-tap gap — more than [minGapMs], so a pen reconnecting at once after dropping out is
 * not mistaken for it — and within [doubleTapTimeoutMs] of the first tap lifting.
 */
internal fun discDoubleTapSnaps(
    gapMs: Long,
    distance: Float,
    touchSlop: Float,
    minGapMs: Long,
    doubleTapTimeoutMs: Long,
): Boolean =
    gapMs > minGapMs && gapMs <= doubleTapTimeoutMs && distance <= touchSlop * 2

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

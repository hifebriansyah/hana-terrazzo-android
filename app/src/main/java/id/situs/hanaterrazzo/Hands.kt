package id.situs.hanaterrazzo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.atan2

/**
 * What the fingers do with the product in the room; the same as in the AR of `../pocket-web` (`js/ar.js`).
 * [density] is the number of pixels in one dp, so every screen feels the same.
 */
class Hands(
    private val density: Float,
    /** A short tap that was not on the product. */
    private val onTap: (Offset) -> Unit,
    /** One finger drags the product: from where it touched first to where it is now. */
    private val onDrag: (from: Offset, to: Offset, begins: Boolean) -> Unit,
    /** The finger was still for so long that the product went back to its first size and direction. */
    private val onReset: () -> Unit,
) {
    /** Degrees around the vertical axis. */
    var yaw by mutableFloatStateOf(0f)
        private set

    /** 1 is the real size. */
    var size by mutableFloatStateOf(1f)
        private set

    private enum class Doing { NOTHING, WAITING, TURNING, DRAGGING, PINCHING }

    private var doing = Doing.NOTHING
    private var onProduct = false
    private var first = Offset.Zero
    private var last = Offset.Zero
    private var since = 0L
    private var span = 0f
    private var angle = 0f
    private var pinched = 1f // the size before it sticks to 100%

    fun down(at: Offset, product: Boolean, time: Long) {
        doing = Doing.WAITING
        onProduct = product
        first = at
        last = at
        since = time
    }

    /** Also when a finger comes or goes; [fingers] are the ones that stay. */
    fun move(fingers: List<Offset>) {
        if (doing == Doing.NOTHING) return
        if (fingers.size >= 2) pinch(fingers[0], fingers[1]) else if (fingers.size == 1) slide(fingers[0])
    }

    private fun slide(at: Offset) {
        if (doing == Doing.PINCHING) return // the finger that stays after a pinch does nothing
        val begins = doing == Doing.WAITING && (at - first).getDistance() > SLOP * density
        if (begins) {
            doing = if (onProduct) Doing.DRAGGING else Doing.TURNING
            last = at // no jump
        }
        if (doing == Doing.TURNING) yaw += (at.x - last.x) / density * TURN
        if (doing == Doing.DRAGGING) onDrag(first, at, begins)
        last = at
    }

    private fun pinch(a: Offset, b: Offset) {
        val line = b - a
        val newSpan = line.getDistance().coerceAtLeast(1f)
        val newAngle = Math.toDegrees(atan2(line.y, line.x).toDouble()).toFloat()
        if (doing != Doing.PINCHING) {
            doing = Doing.PINCHING
            pinched = size
        } else {
            pinched = (pinched * newSpan / span).coerceIn(SMALLEST, BIGGEST)
            size = if (abs(pinched - 1f) < STICKY) 1f else pinched
            yaw -= (newAngle - angle + 540f) % 360f - 180f // the short way round
        }
        span = newSpan
        angle = newAngle
    }

    fun up() {
        if (doing == Doing.WAITING && !onProduct) onTap(first)
        doing = Doing.NOTHING
    }

    fun cancel() {
        doing = Doing.NOTHING
    }

    /** Called for every camera picture. */
    fun tick(time: Long) {
        if (doing != Doing.WAITING || time - since < HOLD) return
        doing = Doing.NOTHING
        if (yaw == 0f && size == 1f) return
        yaw = 0f
        size = 1f
        onReset()
    }

    fun realSize() {
        size = 1f
    }

    companion object {
        const val HOLD = 600L
        private const val SLOP = 8f
        private const val TURN = .49f
        private const val SMALLEST = .1f
        private const val BIGGEST = 3f
        private const val STICKY = .04f
    }
}

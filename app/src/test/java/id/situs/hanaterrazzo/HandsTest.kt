package id.situs.hanaterrazzo

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HandsTest {
    private val taps = mutableListOf<Offset>()
    private val drags = mutableListOf<Triple<Offset, Offset, Boolean>>()
    private var resets = 0
    private val hands = Hands(2f, { taps += it }, { from, to, begins -> drags += Triple(from, to, begins) }, { resets++ })

    private fun at(x: Int, y: Int) = Offset(x.toFloat(), y.toFloat())
    private fun pinch(vararg steps: Pair<Offset, Offset>) {
        hands.down(steps[0].first, false, 0)
        steps.forEach { hands.move(listOf(it.first, it.second)) }
    }

    @Test fun `a tap beside the product places it, a tap on it does nothing`() {
        hands.down(at(100, 100), false, 0); hands.move(listOf(at(105, 100))); hands.up()
        hands.down(at(300, 300), true, 0); hands.up()
        assertEquals(listOf(at(100, 100)), taps)
        assertEquals(0f, hands.yaw)
    }

    @Test fun `a drag beside the product turns it`() {
        hands.down(at(100, 100), false, 0)
        hands.move(listOf(at(120, 100))); hands.move(listOf(at(320, 100))); hands.up()
        assertEquals(49f, hands.yaw, .01f)
        assertTrue(taps.isEmpty() && drags.isEmpty())
    }

    @Test fun `a drag on the product moves it`() {
        hands.down(at(100, 100), true, 0)
        hands.move(listOf(at(150, 100))); hands.move(listOf(at(160, 100))); hands.up()
        assertEquals(listOf(Triple(at(100, 100), at(150, 100), true), Triple(at(100, 100), at(160, 100), false)), drags)
        assertEquals(0f, hands.yaw)
    }

    @Test fun `two fingers resize between 10 and 300 percent`() {
        pinch(at(0, 0) to at(100, 0), at(0, 0) to at(200, 0))
        assertEquals(2f, hands.size, .001f)
        hands.move(listOf(at(0, 0), at(2000, 0)))
        assertEquals(3f, hands.size, .001f)
        hands.move(listOf(at(0, 0), at(1, 0)))
        assertEquals(.1f, hands.size, .001f)
        assertEquals(0f, hands.yaw)
    }

    @Test fun `near the real size it sticks to it, and slow fingers get away again`() {
        pinch(at(0, 0) to at(1000, 0), at(0, 0) to at(1030, 0))
        assertEquals(1f, hands.size)
        hands.move(listOf(at(0, 0), at(1060, 0)))
        assertEquals(1.06f, hands.size, .001f)
    }

    @Test fun `two fingers turn it the short way round`() {
        pinch(at(0, 0) to at(100, 0), at(0, 0) to at(0, 100)) // a quarter clockwise on the screen
        assertEquals(-90f, hands.yaw, .01f)
        hands.cancel()
        pinch(at(0, 0) to at(-100, 1), at(0, 0) to at(-100, -1))
        assertEquals(-91.146f, hands.yaw, .01f)
    }

    @Test fun `after a pinch the finger that stays does nothing`() {
        pinch(at(0, 0) to at(100, 0), at(0, 0) to at(200, 0))
        hands.move(listOf(at(400, 0))); hands.up()
        assertEquals(0f, hands.yaw)
        assertTrue(taps.isEmpty())
    }

    @Test fun `holding still resets size and direction, and is not a tap`() {
        pinch(at(0, 0) to at(100, 0), at(0, 0) to at(0, 200)); hands.up()
        hands.down(at(0, 0), false, 1000)
        hands.tick(1000 + Hands.HOLD - 1)
        assertEquals(0, resets)
        hands.tick(1000 + Hands.HOLD); hands.up()
        assertEquals(1, resets)
        assertEquals(0f, hands.yaw)
        assertEquals(1f, hands.size)
        assertTrue(taps.isEmpty())
    }
}

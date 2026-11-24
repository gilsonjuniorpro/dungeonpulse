/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import dungeonpulse.ca.pulse.world.Node

class MotionTest {

    @Test
    fun moveToReachesEnd() {
        val node = Node()
        val motion = MoveTo(1f, 0f, 0f, 10f, 20f)
        node.startMotion(motion)
        node.update(1f)
        assertEquals(10f, node.x, 0.0001f)
        assertEquals(20f, node.y, 0.0001f)
        assertTrue(motion.isFinished)
    }

    @Test
    fun easeQuadOutIsAheadOfLinear() {
        val linear = MoveTo(1f, 0f, 0f, 10f, 0f, Ease.Linear)
        val eased = MoveTo(1f, 0f, 0f, 10f, 0f, Ease.QuadOut)
        val linearNode = Node()
        val easedNode = Node()
        linear.update(linearNode, 0.5f)
        eased.update(easedNode, 0.5f)
        assertTrue(easedNode.x > linearNode.x)
    }

    @Test
    fun fadeInSetsAlpha() {
        val node = Node()
        node.color.alpha = 0f
        node.startMotion(fadeIn(0.5f))
        node.update(0.5f)
        assertEquals(1f, node.color.alpha, 0.0001f)
    }

    @Test
    fun sequenceRunsInOrder() {
        val node = Node()
        node.startMotion(Sequence(Delay(0.5f), MoveTo(0.5f, 0f, 0f, 4f, 0f)))
        node.update(0.5f)
        assertEquals(0f, node.x, 0f)
        node.update(0.5f)
        assertEquals(4f, node.x, 0.0001f)
    }

    @Test
    fun parallelRunsTogether() {
        val node = Node()
        node.startMotion(Parallel(MoveTo(1f, 0f, 0f, 10f, 0f), FadeTo(1f, 1f, 0f)))
        node.update(1f)
        assertEquals(10f, node.x, 0.0001f)
        assertEquals(0f, node.color.alpha, 0.0001f)
    }

    @Test
    fun repeatRewinds() {
        val inner = MoveTo(0.5f, 0f, 0f, 2f, 0f)
        val repeat = Repeat(inner, times = 2)
        val node = Node()
        repeat.update(node, 0.5f)
        assertFalse(repeat.isFinished)
        repeat.update(node, 0.5f)
        assertTrue(repeat.isFinished)
    }

    @Test
    fun scaleToBothAxes() {
        val node = Node()
        ScaleTo(1f, 1f, 2f).update(node, 1f)
        assertEquals(2f, node.scaleX, 0f)
        assertEquals(2f, node.scaleY, 0f)
    }

    @Test
    fun cubicInOutEndsAtOne() {
        assertEquals(0f, Ease.CubicInOut.interpolate(0f), 0.0001f)
        assertEquals(1f, Ease.CubicInOut.interpolate(1f), 0.0001f)
        assertEquals(0.5f, Ease.CubicInOut.interpolate(0.5f), 0.0001f)
    }
}

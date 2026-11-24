/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Vector2Test {

    @Test
    fun lengthAndNormalize() {
        val vector = Vector2(3f, 4f)
        assertEquals(5f, vector.length(), 0.0001f)
        vector.normalize()
        assertEquals(1f, vector.length(), 0.0001f)
        assertEquals(0.6f, vector.x, 0.0001f)
        assertEquals(0.8f, vector.y, 0.0001f)
    }

    @Test
    fun fromAnglePointsRight() {
        val vector = Vector2.fromAngle(0f, 10f)
        assertEquals(10f, vector.x, 0.0001f)
        assertEquals(0f, vector.y, 0.0001f)
    }

    @Test
    fun lerpMidpoint() {
        val out = Vector2.lerp(Vector2(0f, 0f), Vector2(10f, 20f), 0.5f)
        assertEquals(5f, out.x, 0f)
        assertEquals(10f, out.y, 0f)
    }
}

class BoundingBoxTest {

    @Test
    fun containsAndOverlaps() {
        val box = BoundingBox(10f, 20f, 30f, 40f)
        assertTrue(box.contains(10f, 20f))
        assertTrue(box.contains(40f, 60f))
        assertFalse(box.contains(9f, 20f))
        assertTrue(box.overlaps(BoundingBox(35f, 50f, 10f, 10f)))
        assertFalse(box.overlaps(BoundingBox(50f, 20f, 5f, 5f)))
    }

    @Test
    fun insetKeepsCenter() {
        val box = BoundingBox(0f, 0f, 100f, 50f)
        val inner = box.inset(0.5f)
        assertEquals(50f, inner.centerX, 0f)
        assertEquals(25f, inner.centerY, 0f)
        assertEquals(50f, inner.width, 0f)
        assertEquals(25f, inner.height, 0f)
    }
}

class AffineMatrixTest {

    @Test
    fun translateThenMap() {
        val matrix = AffineMatrix.translation(5f, 7f)
        val point = matrix.transformPoint(1f, 2f)
        assertEquals(6f, point.x, 0f)
        assertEquals(9f, point.y, 0f)
    }

    @Test
    fun rotate90MapsRightToDown() {
        val matrix = AffineMatrix.rotation(90f)
        val point = matrix.transformPoint(1f, 0f)
        assertEquals(0f, point.x, 0.0001f)
        assertEquals(1f, point.y, 0.0001f)
    }

    @Test
    fun invertRoundTrip() {
        val matrix = AffineMatrix().translate(10f, -4f).rotate(30f).scale(2f, 0.5f)
        val inverse = matrix.invert()
        val composed = matrix.copy().multiplyByLocal(inverse)
        assertEquals(1f, composed.xx, 0.001f)
        assertEquals(0f, composed.xy, 0.001f)
        assertEquals(0f, composed.yx, 0.001f)
        assertEquals(1f, composed.yy, 0.001f)
        assertEquals(0f, composed.translateX, 0.001f)
        assertEquals(0f, composed.translateY, 0.001f)
    }

    @Test
    fun timesRightChainsLocalThenParent() {
        val parent = AffineMatrix.translation(10f, 0f)
        val local = AffineMatrix.translation(3f, 2f)
        val world = parent.copy().multiplyByLocal(local)
        val point = world.transformPoint(0f, 0f)
        assertEquals(13f, point.x, 0f)
        assertEquals(2f, point.y, 0f)
    }
}

class RgbaColorTest {

    @Test
    fun mixHalfway() {
        val out = RgbaColor.black().mix(RgbaColor.white(), 0.5f)
        assertEquals(0.5f, out.red, 0.0001f)
        assertEquals(1f, out.alpha, 0.0001f)
    }
}

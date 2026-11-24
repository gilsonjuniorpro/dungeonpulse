/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.view

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node

class CameraTest {

    @Test
    fun zoomShrinksVisibleBoxAroundCenter() {
        val lens = Camera(0f, 0f, 100f, 100f)
        lens.setCenter(50f, 50f)
        lens.zoom = 2f
        assertEquals(50f, lens.width, 0f)
        assertEquals(50f, lens.height, 0f)
        assertEquals(25f, lens.minX, 0f)
        assertEquals(75f, lens.maxX, 0f)
    }

    @Test
    fun boundCameraClampsCenter() {
        val lens = BoundCamera(0f, 0f, 100f, 100f, BoundingBox(0f, 0f, 200f, 200f))
        lens.setCenter(0f, 0f)
        assertEquals(50f, lens.centerX, 0f)
        assertEquals(50f, lens.centerY, 0f)
        lens.setCenter(200f, 200f)
        assertEquals(150f, lens.centerX, 0f)
        assertEquals(150f, lens.centerY, 0f)
    }

    @Test
    fun chaseFollowsNode() {
        val lens = Camera(0f, 0f, 100f, 80f)
        val node = Node()
        node.setPosition(200f, 40f)
        lens.followedNode = node
        lens.update(0.016f)
        assertEquals(200f, lens.centerX, 0.001f)
        assertEquals(40f, lens.centerY, 0.001f)
    }

    @Test
    fun surfaceToWorldAndBack() {
        val lens = Camera(10f, 20f, 100f, 50f)
        lens.surfaceWidth = 200
        lens.surfaceHeight = 100
        val world = lens.surfaceToWorld(100f, 50f)
        assertEquals(60f, world.x, 0.001f)
        assertEquals(45f, world.y, 0.001f)
        val surface = lens.worldToSurface(world.x, world.y)
        assertEquals(100f, surface.x, 0.001f)
        assertEquals(50f, surface.y, 0.001f)
    }

    @Test
    fun containsNodeWorldPoint() {
        val lens = Camera(0f, 0f, 100f, 100f)
        val node = Node()
        node.setPosition(50f, 50f)
        assertTrue(lens.containsNode(node))
    }

    @Test
    fun smoothCameraEasesTowardTarget() {
        val lens = SmoothCamera(0f, 0f, 100f, 100f, BoundingBox(0f, 0f, 400f, 400f), panSpeed = 1f)
        lens.targetX = 200f
        lens.targetY = 200f
        lens.update(0.5f)
        assertTrue(lens.centerX > 50f)
        assertTrue(lens.centerX < 200f)
    }

    @Test
    fun shakeOffsetsProjectionWithoutMovingCenter() {
        val lens = Camera(0f, 0f, 100f, 80f)
        lens.setCenter(50f, 40f)
        val node = Node()
        node.setPosition(50f, 40f)
        lens.followedNode = node
        val shake = CameraShake(lens, random = kotlin.random.Random(1))
        shake.magnitude = 20f
        shake.decay = 0f
        shake.burst(1f)
        shake.update(0.016f)
        lens.update(0.016f)
        assertEquals(50f, lens.centerX, 0.001f)
        assertEquals(40f, lens.centerY, 0.001f)
        assertTrue(lens.shakeX != 0f || lens.shakeY != 0f)
        assertEquals(lens.minX + lens.shakeX, lens.renderMinX, 0f)
        val world = lens.surfaceToWorld(0f, 0f)
        assertEquals(lens.minX, world.x, 0.001f)
    }

    @Test
    fun splitViewHalvesTheSurface() {
        val left = Camera(0f, 0f, 100f, 80f)
        val right = Camera(0f, 0f, 100f, 80f)
        val split = SplitView(left, right)
        split.layout(200, 80)
        assertEquals(0, left.surfaceX)
        assertEquals(100, left.surfaceWidth)
        assertEquals(100, right.surfaceX)
        assertEquals(100, right.surfaceWidth)
        assertEquals(80, right.surfaceHeight)
    }
}

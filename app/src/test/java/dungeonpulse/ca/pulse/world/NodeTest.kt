/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.input.BoundingBoxHotspot
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.motion.MoveTo
import dungeonpulse.ca.pulse.view.Camera

class NodeTest {

    @Test
    fun worldPointIncludesParent() {
        val root = Node()
        val child = Node()
        root.setPosition(10f, 20f)
        child.setPosition(3f, 4f)
        root += child
        val point = child.worldPoint()
        assertEquals(13f, point.x, 0.0001f)
        assertEquals(24f, point.y, 0.0001f)
    }

    @Test
    fun rotationAroundPivot() {
        val node = Node()
        node.setPivot(10f, 0f)
        node.rotation = 90f
        val pivot = node.worldPoint(10f, 0f)
        assertEquals(10f, pivot.x, 0.001f)
        assertEquals(0f, pivot.y, 0.001f)
        val outer = node.worldPoint(20f, 0f)
        assertEquals(10f, outer.x, 0.001f)
        assertEquals(10f, outer.y, 0.001f)
    }

    @Test
    fun localPointRoundTrip() {
        val node = Node()
        node.setPosition(50f, 60f)
        node.rotation = 45f
        node.setScale(2f)
        val world = node.worldPoint(3f, 4f)
        val local = node.localPoint(world.x, world.y)
        assertEquals(3f, local.x, 0.001f)
        assertEquals(4f, local.y, 0.001f)
    }

    @Test
    fun pausedSkipsSelfButNotChildren() {
        val parent = Node()
        val child = Node()
        parent.attach(child)
        parent.isPaused = true
        child.startMotion(MoveTo(1f, 0f, 0f, 10f, 0f))
        parent.update(1f)
        assertEquals(10f, child.x, 0f)
        assertEquals(0f, parent.x, 0f)
    }

    @Test
    fun renderPushesAndPops() {
        val node = Node()
        val child = Node()
        node.attach(child)
        val brush = RecordingDrawContext()
        node.render(brush, Camera(0f, 0f, 100f, 100f))
        assertTrue(brush.commands.contains("push"))
        assertTrue(brush.commands.contains("pop"))
        assertEquals(brush.commands.count { it == "push" }, brush.commands.count { it == "pop" })
    }

    @Test
    fun detachClearsParent() {
        val parent = Node()
        val child = Node()
        parent.attach(child)
        child.detachSelf()
        assertNull(child.parent)
        assertTrue(parent.children.isEmpty())
    }

    @Test
    fun updateAllowsChildToDetachItself() {
        val root = Node()
        val dying = object : Node() {
            override fun onUpdate(deltaSeconds: Float) {
                detachSelf()
            }
        }
        val other = Node()
        root.attach(dying)
        root.attach(other)
        root.update(0.016f)
        assertNull(dying.parent)
        assertEquals(1, root.children.size)
        assertEquals(other, root.children[0])
    }

    @Test
    fun updaterCanRemoveItself() {
        val node = Node()
        var ticks = 0
        val updater = object : dungeonpulse.ca.pulse.Updatable {
            override fun update(deltaSeconds: Float) {
                ticks++
                node.removeUpdater(this)
            }
        }
        node.addUpdater(updater)
        node.update(0.016f)
        node.update(0.016f)
        assertEquals(1, ticks)
    }

    @Test
    fun sortByZIndex() {
        val root = Node()
        val front = Node().also { it.zIndex = 2 }
        val back = Node().also { it.zIndex = 0 }
        root.attach(front, back)
        root.sortByZIndex()
        assertEquals(back, root.children[0])
        assertEquals(front, root.children[1])
    }
}

class StageTest {

    @Test
    fun modalBlocksUpdate() {
        val stage = Stage()
        val node = Node()
        stage.attach(node)
        node.startMotion(MoveTo(1f, 0f, 0f, 10f, 0f))
        stage.openModal(Stage())
        stage.update(1f)
        assertEquals(0f, node.x, 0f)
    }

    @Test
    fun hotspotCapturesPointer() {
        val stage = Stage()
        var downs = 0
        val hotspot = BoundingBoxHotspot(BoundingBox(0f, 0f, 20f, 20f)) { pointer ->
            if (pointer.kind == Pointer.Kind.Down) downs++
            true
        }
        stage.addHotspot(hotspot)
        assertTrue(stage.handlePointer(Pointer(1, 5f, 5f, Pointer.Kind.Down)))
        assertEquals(1, downs)
        assertFalse(stage.handlePointer(Pointer(1, 50f, 50f, Pointer.Kind.Down)))
    }

    @Test
    fun closeModalRestoresUpdate() {
        val stage = Stage()
        val node = Node()
        stage.attach(node)
        stage.openModal(Stage())
        stage.closeModal()
        node.startMotion(MoveTo(1f, 0f, 0f, 8f, 0f))
        stage.update(1f)
        assertEquals(8f, node.x, 0f)
    }
}

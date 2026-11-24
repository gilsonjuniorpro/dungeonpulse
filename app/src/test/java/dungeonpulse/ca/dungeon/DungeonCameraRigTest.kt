package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonCameraRigTest {
    @Test
    fun followNeverCrossesOuterFloorBounds() {
        val floorBounds = BoundingBox(0f, 0f, 2400f, 1440f)
        val rig = DungeonCameraRig(floorBounds, viewportWidth = 960f, viewportHeight = 540f, panSpeed = 12f)
        val hero = Node().apply { setPosition(10f, 10f) }
        rig.follow(hero)

        repeat(60) { rig.update(1f / 60f) }
        assertTrue(rig.camera.minX >= floorBounds.left)
        assertTrue(rig.camera.minY >= floorBounds.top)

        hero.setPosition(2395f, 1435f)
        repeat(120) { rig.update(1f / 60f) }
        assertTrue(rig.camera.maxX <= floorBounds.right + 0.01f)
        assertTrue(rig.camera.maxY <= floorBounds.bottom + 0.01f)
    }

    @Test
    fun centersViewportWhenRoomIsSmallerThanCamera() {
        val smallRoom = BoundingBox(0f, 0f, 720f, 432f)
        val rig = DungeonCameraRig(smallRoom, viewportWidth = 960f, viewportHeight = 540f)
        rig.snapTo(100f, 100f)
        assertEquals(smallRoom.centerX, rig.camera.centerX, 0.01f)
        assertEquals(smallRoom.centerY, rig.camera.centerY, 0.01f)
    }
}

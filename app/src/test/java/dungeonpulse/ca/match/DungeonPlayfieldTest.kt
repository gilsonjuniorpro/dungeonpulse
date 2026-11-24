package dungeonpulse.ca.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonPlayfieldTest {
    @Test
    fun tileCenterRoundTripsToSameGridCell() {
        val center = DungeonPlayfield.tileCenter(column = 7, row = 4)
        assertEquals(7 * 48f + 24f, center.x, 0.001f)
        assertEquals(4 * 48f + 24f, center.y, 0.001f)
        assertEquals(7, DungeonPlayfield.worldToColumn(center.x))
        assertEquals(4, DungeonPlayfield.worldToRow(center.y))
    }

    @Test
    fun worldToTileHandlesNegativeCoordinatesWithFloor() {
        assertEquals(-1, DungeonPlayfield.worldToColumn(-1f))
        assertEquals(-1, DungeonPlayfield.worldToRow(-48f))
    }

    @Test
    fun hudSafeBoundsFitsInsideVirtualViewport() {
        val safe = DungeonPlayfield.hudSafeBounds()
        assertTrue(safe.left > 0f)
        assertTrue(safe.top > 0f)
        assertTrue(safe.right < DungeonPlayfield.WIDTH)
        assertTrue(safe.bottom < DungeonPlayfield.HEIGHT)
    }
}

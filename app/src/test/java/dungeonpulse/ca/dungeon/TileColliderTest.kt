package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TileColliderTest {
    private val tile = DungeonPlayfield.TILE_SIZE

    @Test
    fun diagonalMotionSlidesAlongNorthWall() {
        val bp = RoomBlueprint.walledRoom(columns = 9, rows = 7)
        val collider = TileCollider(bp, tile)
        val startX = 2.5f * tile
        val startY = 1.5f * tile

        val res = collider.move(startX, startY, dx = 40f, dy = -60f, halfExtent = 14f)
        assertFalse("X should continue sliding freely", res.hitX)
        assertTrue("Y should stop against north wall", res.hitY)
        assertTrue(res.x > startX + 39f)
        assertTrue(res.y >= tile + 14f)
    }

    @Test
    fun highSpeedDashCannotTunnelThroughPerimeterWall() {
        val bp = RoomBlueprint.walledRoom(columns = 9, rows = 7)
        val collider = TileCollider(bp, tile)
        val startX = 4.5f * tile
        val startY = 3.5f * tile

        val res = collider.move(startX, startY, dx = 900f, dy = 0f, halfExtent = 14f)
        assertTrue(res.hitX)
        assertTrue("Hero must stay inside east wall", res.x < 8f * tile)
        assertFalse(collider.overlapsSolid(res.x, res.y, 14f))
    }

    @Test
    fun lockedDoorBlocksUntilPassableCallbackReturnsTrue() {
        val base = RoomBlueprint.walledRoom(columns = 7, rows = 5)
        val withDoor = base.withTiles(mapOf(GridCell(6, 2) to TileKind.Door))
        var open = false
        val collider = TileCollider(withDoor, tile, isDoorPassable = { _, _ -> open })

        val blocked = collider.move(5.5f * tile, 2.5f * tile, dx = 40f, dy = 0f, halfExtent = 12f)
        assertTrue(blocked.hitX)

        open = true
        val passed = collider.move(5.5f * tile, 2.5f * tile, dx = 40f, dy = 0f, halfExtent = 12f)
        assertFalse(passed.hitX)
        assertTrue(passed.x > 6f * tile)
    }
}

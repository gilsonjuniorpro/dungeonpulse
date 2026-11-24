package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.AStar
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomBlueprintTest {
    @Test
    fun walledRoomBuildsPerimeterWallsCornerTorchesAndWalkableInterior() {
        val room = RoomBlueprint.walledRoom(columns = 11, rows = 7, pillars = true)
        assertEquals(TileKind.Wall, room.tileAt(0, 0))
        assertEquals(TileKind.Floor, room.tileAt(5, 3))
        assertEquals(4, room.findTiles(TileKind.Torch).size)
        assertEquals(4, room.findTiles(TileKind.Pillar).size)

        val grid = room.toBooleanGrid()
        assertFalse(grid.isWalkable(GridCell(0, 0)))
        assertFalse(grid.isWalkable(GridCell(3, 2)))
        assertTrue(grid.isWalkable(GridCell(1, 1)))

        val path = AStar(grid).find(GridCell(1, 1), GridCell(9, 5))
        assertTrue("A* should find a path around interior pillars", path.isNotEmpty())
        assertEquals(GridCell(1, 1), path.first())
        assertEquals(GridCell(9, 5), path.last())
    }

    @Test
    fun tileLayerExportsExactGids() {
        val room = RoomBlueprint.walledRoom(columns = 7, rows = 5)
        val layer = room.toTileLayer("crypt")
        assertEquals("crypt", layer.name)
        assertEquals(TileKind.Wall.gid, layer.gid(0, 0))
        assertEquals(TileKind.Floor.gid, layer.gid(3, 2))
        assertEquals(TileKind.Torch.gid, layer.gid(2, 0))
    }
}

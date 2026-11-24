package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomVisibilityMapTest {
    @Test
    fun visitingRoomsTransitionsUnseenToScoutedActiveAndExplored() {
        val graph = DungeonFloorBuilder.build(seed = 909L, roomCount = 6)
        val fog = RoomVisibilityMap(graph)
        val startId = graph.startRoom!!.id
        val firstNeighbor = graph.neighbors(startId).first().id

        assertEquals(RoomVisibility.Active, fog.visibility(startId))
        assertEquals(RoomVisibility.Scouted, fog.visibility(firstNeighbor))
        assertEquals(1, fog.exploredCount())

        fog.visitRoom(firstNeighbor)
        assertEquals(RoomVisibility.Explored, fog.visibility(startId))
        assertEquals(RoomVisibility.Active, fog.visibility(firstNeighbor))
        assertEquals(2, fog.exploredCount())
    }

    @Test
    fun floodFillStopsAtSolidWallsAndMaxSteps() {
        val blocked = setOf(GridCell(2, 0), GridCell(2, 1), GridCell(2, 2))
        val grid = BooleanGrid.open(columns = 5, rows = 3, blocked = blocked)

        val revealed = RoomVisibilityMap.floodFill(grid, GridCell(0, 1))
        assertEquals(6, revealed.size)
        assertFalse(GridCell(3, 1) in revealed)

        val limited = RoomVisibilityMap.floodFill(grid, GridCell(0, 1), maxSteps = 1)
        assertTrue(GridCell(0, 1) in limited)
        assertTrue(GridCell(1, 1) in limited)
        assertFalse(GridCell(1, 0) in limited)
    }
}

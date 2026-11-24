package dungeonpulse.ca.dungeon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MinimapModelTest {
    @Test
    fun snapshotExcludesUnseenRoomsAndTracksLinksBetweenVisibleRooms() {
        val graph = DungeonFloorBuilder.build(seed = 333L, roomCount = 7)
        val fog = RoomVisibilityMap(graph)
        val doors = DoorController(graph)

        val initial = MinimapModel.buildSnapshot(graph, fog, doors)
        val startNeighbors = graph.neighbors(graph.startRoom!!.id).size
        assertEquals(1 + startNeighbors, initial.cells.size)
        assertEquals(startNeighbors, initial.links.size)
        assertTrue(initial.cells.none { it.visibility == RoomVisibility.Unseen })
    }
}

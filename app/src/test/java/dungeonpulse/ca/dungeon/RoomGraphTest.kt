package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RoomGraphTest {
    @Test
    fun cardinalDirectionsPairOppositesCorrectly() {
        for (dir in CardinalDirection.entries) {
            assertEquals(dir, dir.opposite().opposite())
            assertEquals(0, dir.dx + dir.opposite().dx)
            assertEquals(0, dir.dy + dir.opposite().dy)
        }
    }

    @Test
    fun graphResolvesRoomsByIdCoordinateAndDirection() {
        val bp = RoomBlueprint.walledRoom(9, 7)
        val start = RoomNode(0, 0, 0, RoomKind.Start, bp)
        val combat = RoomNode(1, 1, 0, RoomKind.Combat, bp)
        val graph = RoomGraph(
            rooms = listOf(start, combat),
            edges = listOf(
                RoomEdge(0, 1, CardinalDirection.East),
                RoomEdge(1, 0, CardinalDirection.West),
            ),
        )
        assertEquals(start, graph.startRoom)
        assertEquals(combat, graph.roomAt(1, 0))
        assertNotNull(graph.edge(0, CardinalDirection.East))
        assertEquals(listOf(combat), graph.neighbors(0))
    }
}

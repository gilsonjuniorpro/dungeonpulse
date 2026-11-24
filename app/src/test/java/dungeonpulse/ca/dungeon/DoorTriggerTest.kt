package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoorTriggerTest {
    @Test
    fun reportsBlockedByKeyUntilUnlockedThenCrosses() {
        val bp = RoomBlueprint.walledRoom(11, 7)
        val graph = RoomGraph(
            rooms = listOf(
                RoomNode(0, 0, 0, RoomKind.Start, bp),
                RoomNode(1, 1, 0, RoomKind.Boss, bp),
            ),
            edges = listOf(
                RoomEdge(0, 1, CardinalDirection.East, requiresKey = true),
                RoomEdge(1, 0, CardinalDirection.West, requiresKey = true),
            ),
        )
        val floor = CorridorStitcher.stitch(graph)
        val doors = DoorController(graph)
        val triggers = DoorTriggerSystem(graph, floor, doors)

        val eastZone = triggers.zonesByRoom[0]!!.first()
        val cx = eastZone.bounds.centerX
        val cy = eastZone.bounds.centerY

        assertEquals(DoorTriggerOutcome.BlockedByKey(1), triggers.evaluate(0, cx, cy))

        assertTrue(doors.unlockWithKey(0, 1))
        assertEquals(
            DoorTriggerOutcome.Crossed(1, CardinalDirection.East),
            triggers.evaluate(0, cx, cy),
        )
    }
}

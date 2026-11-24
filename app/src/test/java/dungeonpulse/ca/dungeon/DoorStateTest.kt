package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DoorStateTest {
    @Test
    fun combatSealLocksOpenDoorsWithoutOverwritingKeyLock() {
        val bp = RoomBlueprint.walledRoom(9, 7)
        val graph = RoomGraph(
            rooms = listOf(
                RoomNode(0, 0, 0, RoomKind.Start, bp),
                RoomNode(1, 1, 0, RoomKind.Combat, bp),
                RoomNode(2, 2, 0, RoomKind.Boss, bp),
            ),
            edges = listOf(
                RoomEdge(0, 1, CardinalDirection.East),
                RoomEdge(1, 0, CardinalDirection.West),
                RoomEdge(1, 2, CardinalDirection.East, requiresKey = true),
                RoomEdge(2, 1, CardinalDirection.West, requiresKey = true),
            ),
        )
        val doors = DoorController(graph)
        assertEquals(DoorState.Open, doors.state(0, 1))
        assertEquals(DoorState.LockedKey, doors.state(1, 2))

        doors.sealForCombat(1)
        assertEquals(DoorState.LockedCombat, doors.state(0, 1))
        assertEquals(DoorState.LockedKey, doors.state(1, 2))

        doors.releaseCombatSeal(1)
        assertEquals(DoorState.Open, doors.state(0, 1))
        assertEquals(DoorState.LockedKey, doors.state(1, 2))

        assertTrue(doors.unlockWithKey(1, 2))
        assertFalse(doors.unlockWithKey(1, 2))
        assertTrue(doors.isOpen(1, 2))
    }
}

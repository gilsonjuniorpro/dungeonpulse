package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomGraphValidatorTest {
    private val bp = RoomBlueprint.walledRoom(9, 7)

    @Test
    fun acceptsConnectedGraphWithObtainableKeyBeforeLockedBossDoor() {
        val graph = RoomGraph(
            rooms = listOf(
                RoomNode(0, 0, 0, RoomKind.Start, bp),
                RoomNode(1, 1, 0, RoomKind.Combat, bp, grantsVaultKey = true),
                RoomNode(2, 2, 0, RoomKind.Boss, bp),
            ),
            edges = listOf(
                RoomEdge(0, 1, CardinalDirection.East),
                RoomEdge(1, 0, CardinalDirection.West),
                RoomEdge(1, 2, CardinalDirection.East, requiresKey = true),
                RoomEdge(2, 1, CardinalDirection.West, requiresKey = true),
            ),
        )
        val result = RoomGraphValidator.validate(graph)
        assertTrue("Expected valid graph: ${result.errors}", result.isValid)
    }

    @Test
    fun rejectsOrphanRoomAndSoftLockedBoss() {
        val graph = RoomGraph(
            rooms = listOf(
                RoomNode(0, 0, 0, RoomKind.Start, bp),
                RoomNode(1, 1, 0, RoomKind.Boss, bp),
                RoomNode(2, 5, 5, RoomKind.Treasure, bp),
            ),
            edges = listOf(
                RoomEdge(0, 1, CardinalDirection.East, requiresKey = true),
                RoomEdge(1, 0, CardinalDirection.West, requiresKey = true),
            ),
        )
        val result = RoomGraphValidator.validate(graph)
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("orphan") })
        assertTrue(result.errors.any { it.contains("soft-locked") })
    }
}

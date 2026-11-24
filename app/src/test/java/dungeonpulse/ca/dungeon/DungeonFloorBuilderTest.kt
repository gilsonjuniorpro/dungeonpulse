package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonFloorBuilderTest {
    @Test
    fun generatesValidSolvableFloorsAcrossThirtySeeds() {
        for (seed in 1L..30L) {
            val graph = DungeonFloorBuilder.build(seed = 1000L + seed, roomCount = 6 + (seed.toInt() % 5))
            val validation = RoomGraphValidator.validate(graph)
            assertTrue("Seed $seed invalid: ${validation.errors}", validation.isValid)
            assertEquals(RoomKind.Start, graph.startRoom?.kind)
            assertEquals(RoomKind.Boss, graph.bossRoom?.kind)
            assertTrue(graph.rooms.any { it.grantsVaultKey })
        }
    }

    @Test
    fun builderIsDeterministicForSameSeed() {
        val a = DungeonFloorBuilder.build(seed = 8080L, roomCount = 8)
        val b = DungeonFloorBuilder.build(seed = 8080L, roomCount = 8)
        assertEquals(a.rooms.map { Triple(it.id, it.gridX, it.gridY) }, b.rooms.map { Triple(it.id, it.gridX, it.gridY) })
        assertEquals(a.edges, b.edges)
    }
}

package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Test

class LootPoolTest {
    @Test
    fun magnetPullsNearbyLootAndRecyclesIntoPool() {
        val pool = LootPool(initialCapacity = 8)
        pool.spawn(LootKind.Credits, amount = 15, x = 180f, y = 100f)
        val collected = mutableListOf<Pair<LootKind, Int>>()

        repeat(30) {
            pool.update(heroX = 100f, heroY = 100f, deltaSeconds = 1f / 60f) { kind, amt ->
                collected += kind to amt
            }
        }
        assertEquals(listOf(LootKind.Credits to 15), collected)
        assertEquals(0, pool.activeLoot.size)
        assertEquals(8, pool.createdCount)
    }
}

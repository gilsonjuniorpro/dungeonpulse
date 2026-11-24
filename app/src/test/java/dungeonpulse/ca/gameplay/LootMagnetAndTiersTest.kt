package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LootMagnetAndTiersTest {
    @Test
    fun magneticPullCollectsNearbyLootAndChestsOpenOnce() {
        val pool = LootPool(initialCapacity = 8)
        pool.spawn(LootKind.Credits, 30, 80f, 0f)
        var collected = 0
        repeat(40) {
            pool.update(0f, 0f, 1f / 60f) { kind, amount ->
                if (kind == LootKind.Credits) collected += amount
            }
        }
        assertEquals(30, collected)
        assertTrue(pool.activeLoot.isEmpty())

        val rng = DungeonSeed(1234L)
        val runed = ChestEntity(1, ChestTier.Runed, 0f, 0f, containsVaultKey = true)
        val first = runed.open(rng)
        val second = runed.open(rng)
        assertTrue(first.any { it.kind == LootKind.VaultKey })
        assertTrue(second.isEmpty())
    }
}

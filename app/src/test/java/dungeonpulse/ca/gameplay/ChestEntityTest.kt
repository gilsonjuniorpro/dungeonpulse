package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChestEntityTest {
    @Test
    fun chestOpensOnceAndDropsVaultKeyWhenConfigured() {
        val chest = ChestEntity(1, ChestTier.Runed, 200f, 200f, containsVaultKey = true)
        assertTrue(chest.isInReach(220f, 210f))

        val first = chest.open(DungeonSeed(99L))
        assertTrue(chest.isOpened)
        assertTrue(first.any { it.kind == LootKind.VaultKey })
        assertTrue(first.any { it.kind == LootKind.Credits && it.amount >= 65 })
        assertEquals(emptyList<LootDrop>(), chest.open(DungeonSeed(99L)))
    }
}

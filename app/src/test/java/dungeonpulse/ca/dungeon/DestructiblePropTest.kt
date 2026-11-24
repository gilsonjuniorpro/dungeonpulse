package dungeonpulse.ca.dungeon

import dungeonpulse.ca.util.DungeonSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DestructiblePropTest {
    @Test
    fun crateBreaksOnceAndIgnoresSubsequentDamage() {
        val crate = DestructibleProp(id = 1, kind = PropKind.Crate, worldX = 120f, worldY = 160f)
        assertFalse(crate.takeDamage(10))
        assertFalse(crate.isBroken)
        assertTrue(crate.takeDamage(10))
        assertTrue(crate.isBroken)
        assertFalse("Second lethal hit must not double-trigger break", crate.takeDamage(10))
        assertEquals(0, crate.hp)

        val rng = DungeonSeed(1234L)
        val drops = (1..20).map { crate.rollCreditShardDrop(rng) }
        assertTrue("Expected some shards across 20 rolls", drops.any { it in 3..8 })
    }
}

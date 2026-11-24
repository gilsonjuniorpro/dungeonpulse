package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.util.DungeonSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LootTableTest {
    @Test
    fun bossesAlwaysDropHealthAndHigherCreditsThanRegularFoes() {
        val bossDrops = LootTable.rollEnemyDrops(EnemyKind.Boss, levelId = 5, rng = DungeonSeed(42L))
        val bruiserDrops = LootTable.rollEnemyDrops(EnemyKind.Bruiser, levelId = 5, rng = DungeonSeed(42L))

        val bossCredits = bossDrops.first { it.kind == LootKind.Credits }.amount
        val bruiserCredits = bruiserDrops.first { it.kind == LootKind.Credits }.amount
        assertTrue(bossCredits > bruiserCredits * 4)
        assertTrue(bossDrops.any { it.kind == LootKind.HealthOrb })

        // Determinism
        assertEquals(bossDrops, LootTable.rollEnemyDrops(EnemyKind.Boss, levelId = 5, rng = DungeonSeed(42L)))
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroUpgradeScalingTest {
    @Test
    fun upgradesScaleMonotonicallyAcrossAllHeroes() {
        for (hero in HeroId.entries) {
            val rank0 = HeroStatsCalculator.effectiveSpec(hero, emptyMap())
            val rank5 = HeroStatsCalculator.effectiveSpec(
                hero,
                UpgradeKind.entries.associateWith { UpgradeCatalog.MAX_RANK },
            )
            assertTrue(rank5.maxHp > rank0.maxHp)
            assertTrue(rank5.attackDamage > rank0.attackDamage)
            assertTrue(rank5.moveSpeed > rank0.moveSpeed)
            assertTrue(rank5.maxShield > rank0.maxShield)
            assertTrue(rank5.attackCooldownSeconds < rank0.attackCooldownSeconds)
            assertTrue(rank5.specialCooldownSeconds < rank0.specialCooldownSeconds)
        }
    }
}

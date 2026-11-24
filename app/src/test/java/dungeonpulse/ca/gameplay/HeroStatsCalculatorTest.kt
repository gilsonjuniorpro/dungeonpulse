package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroStatsCalculatorTest {
    @Test
    fun upgradesEnhanceEveryHeroAttribute() {
        val base = HeroCatalog.spec(HeroId.Arcane)
        val upgraded = HeroStatsCalculator.effectiveSpec(
            HeroId.Arcane,
            mapOf(
                UpgradeKind.Vitality to 3,
                UpgradeKind.Power to 2,
                UpgradeKind.Swiftness to 2,
                UpgradeKind.Haste to 3,
                UpgradeKind.Shield to 4,
            ),
        )
        assertTrue(upgraded.maxHp > base.maxHp)
        assertTrue(upgraded.attackDamage > base.attackDamage)
        assertTrue(upgraded.moveSpeed > base.moveSpeed)
        assertTrue(upgraded.attackCooldownSeconds < base.attackCooldownSeconds)
        assertTrue(upgraded.specialCooldownSeconds < base.specialCooldownSeconds)
        assertTrue(upgraded.maxShield > base.maxShield)
    }
}

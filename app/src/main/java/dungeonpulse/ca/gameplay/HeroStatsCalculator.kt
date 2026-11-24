package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId

/** Applies permanent Armory upgrade ranks (`0..5`) onto a base [HeroSpec]. */
object HeroStatsCalculator {
    fun effectiveSpec(heroId: HeroId, ranks: Map<UpgradeKind, Int>): HeroSpec {
        val base = HeroCatalog.spec(heroId)
        val vit = (ranks[UpgradeKind.Vitality] ?: 0).coerceIn(0, UpgradeCatalog.MAX_RANK)
        val pow = (ranks[UpgradeKind.Power] ?: 0).coerceIn(0, UpgradeCatalog.MAX_RANK)
        val swift = (ranks[UpgradeKind.Swiftness] ?: 0).coerceIn(0, UpgradeCatalog.MAX_RANK)
        val haste = (ranks[UpgradeKind.Haste] ?: 0).coerceIn(0, UpgradeCatalog.MAX_RANK)
        val shd = (ranks[UpgradeKind.Shield] ?: 0).coerceIn(0, UpgradeCatalog.MAX_RANK)

        val cooldownFactor = (1f - haste * 0.06f).coerceAtLeast(0.65f)
        return base.copy(
            maxHp = base.maxHp + vit * 16,
            attackDamage = base.attackDamage + pow * 4,
            moveSpeed = base.moveSpeed + swift * 11f,
            attackCooldownSeconds = base.attackCooldownSeconds * cooldownFactor,
            specialCooldownSeconds = base.specialCooldownSeconds * cooldownFactor,
            maxShield = base.maxShield + shd * 10,
        )
    }
}

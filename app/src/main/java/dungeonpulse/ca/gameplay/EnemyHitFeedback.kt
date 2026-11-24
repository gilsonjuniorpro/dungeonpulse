package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed

/** Summary returned whenever a hero strike hits an [EnemyEntity]. */
data class EnemyHitReport(
    val damageApplied: Int,
    val isCritical: Boolean,
    val hitStopSeconds: Float,
    val killed: Boolean,
)

/**
 * Applies hero weapon/special damage to an [EnemyEntity] with hit-flash and [KnockbackPhysics] impulse.
 */
object EnemyHitFeedback {
    fun applyHit(
        enemy: EnemyEntity,
        rawDamage: Int,
        knockbackDirX: Float,
        knockbackDirY: Float,
        knockbackForce: Float,
        physics: KnockbackPhysics? = null,
        critChance: Float = 0.12f,
        rng: DungeonSeed? = null,
    ): EnemyHitReport {
        if (!enemy.isAlive) {
            return EnemyHitReport(0, isCritical = false, hitStopSeconds = 0f, killed = false)
        }
        val outcome = CombatDamageResolver.resolve(
            rawDamage = rawDamage,
            flatArmor = enemy.spec.armor,
            critChance = critChance,
            rng = rng,
        )
        val applied = enemy.takeDamage(outcome.finalDamage)
        val killed = applied > 0 && !enemy.isAlive
        if (applied > 0 && knockbackForce > 0f) {
            physics?.applyImpulse(enemy.id, knockbackDirX, knockbackDirY, knockbackForce)
        }
        return EnemyHitReport(
            damageApplied = applied,
            isCritical = outcome.isCritical,
            hitStopSeconds = outcome.hitStopSeconds,
            killed = killed,
        )
    }
}

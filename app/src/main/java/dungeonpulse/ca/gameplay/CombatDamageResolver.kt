package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed
import kotlin.math.roundToInt

/** Outcome of resolving one combat strike against a target. */
data class DamageOutcome(
    val finalDamage: Int,
    val isCritical: Boolean,
    val hitStopSeconds: Float,
)

/**
 * Pure combat damage calculator supporting armor mitigation, deterministic crits, and hit-stop.
 */
object CombatDamageResolver {
    const val CRIT_MULTIPLIER: Float = 1.65f
    const val NORMAL_HIT_STOP: Float = 0.025f
    const val CRIT_HIT_STOP: Float = 0.045f

    /**
     * Resolves damage from [rawDamage] against a target with [armor] (`0..0.75` mitigation or flat).
     * Flat armor reduces damage before clamping to at least 1 when [rawDamage] > 0.
     */
    fun resolve(
        rawDamage: Int,
        flatArmor: Int = 0,
        critChance: Float = 0.12f,
        rng: DungeonSeed? = null,
        targetInvulnerable: Boolean = false,
    ): DamageOutcome {
        if (targetInvulnerable || rawDamage <= 0) {
            return DamageOutcome(finalDamage = 0, isCritical = false, hitStopSeconds = 0f)
        }
        val crit = rng != null && rng.chance(critChance.coerceIn(0f, 1f))
        val scaled = if (crit) (rawDamage * CRIT_MULTIPLIER).roundToInt() else rawDamage
        val mitigated = (scaled - flatArmor.coerceAtLeast(0)).coerceAtLeast(1)
        return DamageOutcome(
            finalDamage = mitigated,
            isCritical = crit,
            hitStopSeconds = if (crit) CRIT_HIT_STOP else NORMAL_HIT_STOP,
        )
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.math.RgbaColor

/** Pure base statistics for one playable hero archetype. */
data class HeroSpec(
    val id: HeroId,
    val maxHp: Int,
    val maxShield: Int,
    val maxEnergy: Float,
    val energyRegenPerSecond: Float,
    val moveSpeed: Float,
    val attackDamage: Int,
    val attackCooldownSeconds: Float,
    val dashSpeed: Float,
    val dashDurationSeconds: Float,
    val dashCooldownSeconds: Float,
    val dashEnergyCost: Float,
    val specialCooldownSeconds: Float,
    val accentColor: RgbaColor,
)

/** Pure, Android-free catalog of all 3 Phase 1 heroes. */
object HeroCatalog {
    private val specs: Map<HeroId, HeroSpec> = listOf(
        HeroSpec(
            id = HeroId.Vanguard,
            maxHp = 130,
            maxShield = 40,
            maxEnergy = 100f,
            energyRegenPerSecond = 16f,
            moveSpeed = 195f,
            attackDamage = 26,
            attackCooldownSeconds = 0.36f,
            dashSpeed = 520f,
            dashDurationSeconds = 0.16f,
            dashCooldownSeconds = 0.90f,
            dashEnergyCost = 25f,
            specialCooldownSeconds = 7.5f,
            accentColor = RgbaColor(0.725f, 0.545f, 0.298f, 1f),
        ),
        HeroSpec(
            id = HeroId.Shadow,
            maxHp = 95,
            maxShield = 25,
            maxEnergy = 110f,
            energyRegenPerSecond = 22f,
            moveSpeed = 245f,
            attackDamage = 15,
            attackCooldownSeconds = 0.20f,
            dashSpeed = 620f,
            dashDurationSeconds = 0.14f,
            dashCooldownSeconds = 0.65f,
            dashEnergyCost = 20f,
            specialCooldownSeconds = 6.0f,
            accentColor = RgbaColor(0.420f, 0.880f, 0.720f, 1f),
        ),
        HeroSpec(
            id = HeroId.Arcane,
            maxHp = 100,
            maxShield = 50,
            maxEnergy = 140f,
            energyRegenPerSecond = 26f,
            moveSpeed = 210f,
            attackDamage = 22,
            attackCooldownSeconds = 0.30f,
            dashSpeed = 540f,
            dashDurationSeconds = 0.15f,
            dashCooldownSeconds = 0.80f,
            dashEnergyCost = 22f,
            specialCooldownSeconds = 7.0f,
            accentColor = RgbaColor(0.220f, 0.910f, 0.839f, 1f),
        ),
    ).associateBy { it.id }

    /** Returns the [HeroSpec] for [id]. */
    fun spec(id: HeroId): HeroSpec = specs.getValue(id)

    /** Returns all hero specs in display order. */
    fun all(): List<HeroSpec> = HeroId.entries.map { specs.getValue(it) }
}

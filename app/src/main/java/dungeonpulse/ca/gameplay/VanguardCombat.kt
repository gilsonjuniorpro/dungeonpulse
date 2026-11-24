package dungeonpulse.ca.gameplay

/** Emitted when Vanguard triggers a primary melee cleave swing. */
data class CleaveSwing(
    val hitbox: MeleeHitbox,
    val damage: Int,
    val knockbackForce: Float,
)

/**
 * Vanguard primary weapon controller: broad 110-degree greatsword cleave with strong knockback.
 */
class VanguardCombat(
    private val reachRadius: Float = 72f,
    private val sweepDegrees: Float = 110f,
    private val knockbackForce: Float = 260f,
) {
    /** Seconds remaining until the next swing is allowed. */
    var cooldownSeconds: Float = 0f
        private set

    val isReady: Boolean get() = cooldownSeconds <= 0f

    /** Attempts to perform a cleave in [hero]'s facing direction. Returns null while on cooldown. */
    fun tryAttack(hero: HeroState, damageBonus: Int = 0): CleaveSwing? {
        if (!hero.isAlive || !isReady) return null
        cooldownSeconds = hero.spec.attackCooldownSeconds
        val hitbox = MeleeHitbox(
            originX = hero.x,
            originY = hero.y,
            angleDegrees = hero.facingDegrees,
            radius = reachRadius,
            sweepDegrees = sweepDegrees,
        )
        return CleaveSwing(
            hitbox = hitbox,
            damage = hero.spec.attackDamage + damageBonus,
            knockbackForce = knockbackForce,
        )
    }

    /** Advances weapon cooldown. */
    fun update(deltaSeconds: Float) {
        if (cooldownSeconds > 0f) {
            cooldownSeconds = (cooldownSeconds - deltaSeconds.coerceAtLeast(0f)).coerceAtLeast(0f)
        }
    }
}

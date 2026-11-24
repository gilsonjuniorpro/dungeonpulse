package dungeonpulse.ca.gameplay

/** Result of casting Vanguard's **Aegis Slam** special ability. */
data class AegisSlamResult(
    val shockwave: MeleeHitbox,
    val damage: Int,
    val knockbackForce: Float,
    val shieldRestored: Int,
)

/**
 * Vanguard Special: **Aegis Slam** — circular shockwave knocking back nearby foes and restoring shield.
 */
object VanguardSpecial {
    const val RADIUS: Float = 132f
    const val DAMAGE_MULTIPLIER: Float = 1.9f
    const val KNOCKBACK_FORCE: Float = 420f
    const val SHIELD_GAIN: Int = 25

    /** Executes Aegis Slam centered on [hero]. */
    fun cast(hero: HeroState): AegisSlamResult {
        val restored = hero.vitals.addShield(SHIELD_GAIN)
        hero.vitals.grantInvulnerability(0.25f)
        return AegisSlamResult(
            shockwave = MeleeHitbox(
                originX = hero.x,
                originY = hero.y,
                angleDegrees = 0f,
                radius = RADIUS,
                sweepDegrees = 360f,
            ),
            damage = (hero.spec.attackDamage * DAMAGE_MULTIPLIER).toInt(),
            knockbackForce = KNOCKBACK_FORCE,
            shieldRestored = restored,
        )
    }
}

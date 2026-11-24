package dungeonpulse.ca.gameplay

import kotlin.math.cos
import kotlin.math.sin

/**
 * Shadow primary weapon controller: fast twin-dagger spread spawned into [ProjectilePool].
 */
class ShadowCombat(
    private val projectileSpeed: Float = 560f,
    private val spreadDegrees: Float = 7f,
    private val lifetimeSeconds: Float = 0.75f,
) {
    var cooldownSeconds: Float = 0f
        private set

    val isReady: Boolean get() = cooldownSeconds <= 0f

    /** Fires two symmetric daggers around [hero]'s facing angle. Returns spawned projectiles. */
    fun tryAttack(
        hero: HeroState,
        pool: ProjectilePool,
        damageBonus: Int = 0,
    ): List<Projectile> {
        if (!hero.isAlive || !isReady) return emptyList()
        cooldownSeconds = hero.spec.attackCooldownSeconds
        val baseRad = Math.toRadians(hero.facingDegrees.toDouble())
        val offsetRad = Math.toRadians(spreadDegrees.toDouble())
        val damage = hero.spec.attackDamage + damageBonus

        val left = pool.spawn(
            owner = ProjectileOwner.Hero,
            x = hero.x,
            y = hero.y,
            dirX = cos(baseRad - offsetRad).toFloat(),
            dirY = sin(baseRad - offsetRad).toFloat(),
            speed = projectileSpeed,
            damage = damage,
            radius = 5f,
            lifetimeSeconds = lifetimeSeconds,
            knockbackForce = 75f,
        )
        val right = pool.spawn(
            owner = ProjectileOwner.Hero,
            x = hero.x,
            y = hero.y,
            dirX = cos(baseRad + offsetRad).toFloat(),
            dirY = sin(baseRad + offsetRad).toFloat(),
            speed = projectileSpeed,
            damage = damage,
            radius = 5f,
            lifetimeSeconds = lifetimeSeconds,
            knockbackForce = 75f,
        )
        return listOf(left, right)
    }

    fun update(deltaSeconds: Float) {
        if (cooldownSeconds > 0f) {
            cooldownSeconds = (cooldownSeconds - deltaSeconds.coerceAtLeast(0f)).coerceAtLeast(0f)
        }
    }
}

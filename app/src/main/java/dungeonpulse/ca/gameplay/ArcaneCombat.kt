package dungeonpulse.ca.gameplay

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Arcane primary weapon controller: piercing rune bolt with gentle target homing.
 */
class ArcaneCombat(
    private val boltSpeed: Float = 430f,
    private val pierceCount: Int = 2,
    private val homingTurnRateRadians: Float = 2.6f,
) {
    var cooldownSeconds: Float = 0f
        private set

    val isReady: Boolean get() = cooldownSeconds <= 0f

    /** Fires one piercing rune bolt along [hero]'s facing direction. */
    fun tryAttack(
        hero: HeroState,
        pool: ProjectilePool,
        damageBonus: Int = 0,
    ): Projectile? {
        if (!hero.isAlive || !isReady) return null
        cooldownSeconds = hero.spec.attackCooldownSeconds
        return pool.spawn(
            owner = ProjectileOwner.Hero,
            x = hero.x,
            y = hero.y,
            dirX = hero.aimX,
            dirY = hero.aimY,
            speed = boltSpeed,
            damage = hero.spec.attackDamage + damageBonus,
            radius = 7f,
            lifetimeSeconds = 1.4f,
            pierces = pierceCount,
            knockbackForce = 110f,
            homingTurnRate = homingTurnRateRadians,
        )
    }

    fun update(deltaSeconds: Float) {
        if (cooldownSeconds > 0f) {
            cooldownSeconds = (cooldownSeconds - deltaSeconds.coerceAtLeast(0f)).coerceAtLeast(0f)
        }
    }

    companion object {
        /** Steers a homing [projectile] gently toward ([targetX], [targetY]) while preserving speed. */
        fun steerHoming(projectile: Projectile, targetX: Float, targetY: Float, deltaSeconds: Float) {
            if (projectile.homingTurnRate <= 0f) return
            val speed = hypot(projectile.vx.toDouble(), projectile.vy.toDouble()).toFloat()
            if (speed <= 0.01f) return
            val currentAngle = atan2(projectile.vy.toDouble(), projectile.vx.toDouble())
            val desiredAngle = atan2((targetY - projectile.y).toDouble(), (targetX - projectile.x).toDouble())
            var delta = desiredAngle - currentAngle
            while (delta > Math.PI) delta -= Math.PI * 2.0
            while (delta < -Math.PI) delta += Math.PI * 2.0
            val maxStep = (projectile.homingTurnRate * deltaSeconds.coerceAtLeast(0f)).toDouble()
            val nextAngle = currentAngle + delta.coerceIn(-maxStep, maxStep)
            projectile.vx = (cos(nextAngle) * speed).toFloat()
            projectile.vy = (sin(nextAngle) * speed).toFloat()
        }
    }
}

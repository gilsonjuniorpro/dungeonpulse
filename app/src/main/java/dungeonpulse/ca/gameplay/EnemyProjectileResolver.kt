package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/**
 * Resolves collisions between active [ProjectileOwner.Enemy] projectiles and the player hero.
 */
object EnemyProjectileResolver {
    /**
     * Checks all enemy projectiles in [pool] against [hero], applying damage and recycling hits.
     * Returns total damage applied this tick.
     */
    fun resolveHits(hero: HeroState, pool: ProjectilePool): Int {
        if (!hero.isAlive) return 0
        var totalDamage = 0
        val snapshot = pool.activeProjectiles.toList()
        for (shot in snapshot) {
            if (!shot.active || shot.owner != ProjectileOwner.Enemy) continue
            val dist = hypot((shot.x - hero.x).toDouble(), (shot.y - hero.y).toDouble()).toFloat()
            if (dist <= shot.radius + hero.radius) {
                if (!hero.vitals.isInvulnerable) {
                    totalDamage += hero.vitals.takeDamage(shot.damage)
                    pool.recycle(shot)
                }
            }
        }
        return totalDamage
    }
}

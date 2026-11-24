package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.light.PointLight
import kotlin.math.cos
import kotlin.math.sin

/** Result of casting Arcane's **Rune Nova** special. */
data class RuneNovaResult(
    val projectiles: List<Projectile>,
    val auraLight: PointLight,
)

/**
 * Arcane Special: **Rune Nova** — 8 radial piercing rune bolts paired with an additive cyan [PointLight].
 */
object ArcaneSpecial {
    const val BOLT_COUNT: Int = 8
    const val BOLT_SPEED: Float = 390f
    const val DAMAGE_MULTIPLIER: Float = 1.6f

    /** Casts Rune Nova centered on [hero], spawning bolts into [pool]. */
    fun cast(hero: HeroState, pool: ProjectilePool): RuneNovaResult {
        val damage = (hero.spec.attackDamage * DAMAGE_MULTIPLIER).toInt()
        val spawned = ArrayList<Projectile>(BOLT_COUNT)
        val step = (Math.PI * 2.0) / BOLT_COUNT
        for (i in 0 until BOLT_COUNT) {
            val angle = step * i
            spawned += pool.spawn(
                owner = ProjectileOwner.Hero,
                x = hero.x,
                y = hero.y,
                dirX = cos(angle).toFloat(),
                dirY = sin(angle).toFloat(),
                speed = BOLT_SPEED,
                damage = damage,
                radius = 8f,
                lifetimeSeconds = 1.2f,
                pierces = 1,
                knockbackForce = 180f,
            )
        }
        val light = PointLight(radius = 160f, rings = 6).apply {
            color.set(0.22f, 0.91f, 0.84f, 0.85f)
            setPosition(hero.x, hero.y)
        }
        return RuneNovaResult(spawned, light)
    }
}

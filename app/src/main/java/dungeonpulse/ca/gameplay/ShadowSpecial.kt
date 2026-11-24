package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.TileCollider
import kotlin.math.hypot

/** Result of casting Shadow's **Phantom Blink** special. */
data class PhantomBlinkResult(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val slashWidth: Float,
    val damage: Int,
) {
    /** Returns true when a circular enemy lies along the blink slash corridor. */
    fun hitsCircle(cx: Float, cy: Float, radius: Float): Boolean {
        val vx = endX - startX
        val vy = endY - startY
        val lenSq = vx * vx + vy * vy
        val t = if (lenSq <= 0.0001f) {
            0f
        } else {
            (((cx - startX) * vx + (cy - startY) * vy) / lenSq).coerceIn(0f, 1f)
        }
        val closestX = startX + vx * t
        val closestY = startY + vy * t
        val dist = hypot((cx - closestX).toDouble(), (cy - closestY).toDouble()).toFloat()
        return dist <= slashWidth * 0.5f + radius
    }
}

/**
 * Shadow Special: **Phantom Blink** — high-speed wall-clamped blink slashing every foe crossed.
 */
object ShadowSpecial {
    const val BLINK_DISTANCE: Float = 192f
    const val SLASH_WIDTH: Float = 44f
    const val DAMAGE_MULTIPLIER: Float = 2.6f

    /** Executes Phantom Blink along [hero]'s facing direction safely clamped by [collider]. */
    fun cast(hero: HeroState, collider: TileCollider): PhantomBlinkResult {
        val sx = hero.x
        val sy = hero.y
        val res = collider.move(
            x = sx,
            y = sy,
            dx = hero.aimX * BLINK_DISTANCE,
            dy = hero.aimY * BLINK_DISTANCE,
            halfExtent = hero.radius,
        )
        hero.setPosition(res.x, res.y)
        hero.vitals.grantInvulnerability(0.32f)
        return PhantomBlinkResult(
            startX = sx,
            startY = sy,
            endX = res.x,
            endY = res.y,
            slashWidth = SLASH_WIDTH,
            damage = (hero.spec.attackDamage * DAMAGE_MULTIPLIER).toInt(),
        )
    }
}

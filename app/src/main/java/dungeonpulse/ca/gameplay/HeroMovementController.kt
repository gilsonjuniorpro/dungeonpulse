package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.MoveResolution
import dungeonpulse.ca.dungeon.TileCollider
import kotlin.math.hypot

/**
 * Translates joystick / keyboard directional input into smooth hero movement resolved via [TileCollider].
 */
class HeroMovementController(
    private val deadzone: Float = 0.12f,
    private val accelerationRate: Float = 18f,
    private val frictionRate: Float = 14f,
) {
    /**
     * Advances [hero] position for [deltaSeconds] given raw analog axes (`-1..1`).
     */
    fun step(
        hero: HeroState,
        axisX: Float,
        axisY: Float,
        collider: TileCollider,
        deltaSeconds: Float,
    ): MoveResolution {
        if (!hero.isAlive) {
            hero.vx = 0f
            hero.vy = 0f
            return MoveResolution(hero.x, hero.y, hitX = false, hitY = false)
        }

        val dt = deltaSeconds.coerceAtLeast(0f)
        val rawMag = hypot(axisX.toDouble(), axisY.toDouble()).toFloat()
        val targetVx: Float
        val targetVy: Float
        if (rawMag < deadzone) {
            targetVx = 0f
            targetVy = 0f
        } else {
            val clampedMag = rawMag.coerceAtMost(1f)
            val normX = axisX / rawMag
            val normY = axisY / rawMag
            hero.setAim(normX, normY)
            targetVx = normX * clampedMag * hero.spec.moveSpeed
            targetVy = normY * clampedMag * hero.spec.moveSpeed
        }

        val blendRate = if (rawMag >= deadzone) accelerationRate else frictionRate
        val t = (blendRate * dt).coerceIn(0f, 1f)
        hero.vx += (targetVx - hero.vx) * t
        hero.vy += (targetVy - hero.vy) * t
        if (rawMag < deadzone && hypot(hero.vx.toDouble(), hero.vy.toDouble()) < 1.0) {
            hero.vx = 0f
            hero.vy = 0f
        }

        val res = collider.move(hero.x, hero.y, hero.vx * dt, hero.vy * dt, hero.radius)
        hero.setPosition(res.x, res.y)
        if (res.hitX) hero.vx = 0f
        if (res.hitY) hero.vy = 0f
        return res
    }
}

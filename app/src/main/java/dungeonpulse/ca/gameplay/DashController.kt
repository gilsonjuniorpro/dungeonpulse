package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.MoveResolution
import dungeonpulse.ca.dungeon.TileCollider
import kotlin.math.hypot

/**
 * Manages burst dashes with locked direction, energy cost, cooldown, and dash i-frames.
 */
class DashController {
    /** Remaining active dash duration in seconds. */
    var activeSeconds: Float = 0f
        private set

    /** Remaining cooldown seconds before the next dash can trigger. */
    var cooldownSeconds: Float = 0f
        private set

    private var dirX: Float = 1f
    private var dirY: Float = 0f

    /** True while the hero is mid-dash. */
    val isDashing: Boolean get() = activeSeconds > 0f

    /** True when cooldown has elapsed and no dash is active. */
    val isReady: Boolean get() = !isDashing && cooldownSeconds <= 0f

    /**
     * Attempts to start a dash along ([inputX], [inputY]) or the hero's current facing vector.
     */
    fun tryDash(hero: HeroState, inputX: Float = 0f, inputY: Float = 0f): Boolean {
        if (!hero.isAlive || !isReady) return false
        if (!hero.vitals.spendEnergy(hero.spec.dashEnergyCost)) return false

        val mag = hypot(inputX.toDouble(), inputY.toDouble()).toFloat()
        if (mag > 0.1f) {
            dirX = inputX / mag
            dirY = inputY / mag
            hero.setAim(dirX, dirY)
        } else {
            dirX = hero.aimX
            dirY = hero.aimY
        }

        activeSeconds = hero.spec.dashDurationSeconds
        cooldownSeconds = hero.spec.dashCooldownSeconds
        hero.vitals.grantInvulnerability(hero.spec.dashDurationSeconds + 0.05f)
        return true
    }

    /** Advances dash motion and cooldown timers. Returns null when not actively dashing. */
    fun update(hero: HeroState, collider: TileCollider, deltaSeconds: Float): MoveResolution? {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (cooldownSeconds > 0f) {
            cooldownSeconds = (cooldownSeconds - dt).coerceAtLeast(0f)
        }
        if (!isDashing) return null

        val stepDt = minOf(dt, activeSeconds)
        activeSeconds = (activeSeconds - dt).coerceAtLeast(0f)
        val dx = dirX * hero.spec.dashSpeed * stepDt
        val dy = dirY * hero.spec.dashSpeed * stepDt
        val res = collider.move(hero.x, hero.y, dx, dy, hero.radius)
        hero.setPosition(res.x, res.y)
        if (res.hitX && res.hitY) {
            activeSeconds = 0f
        }
        return res
    }
}

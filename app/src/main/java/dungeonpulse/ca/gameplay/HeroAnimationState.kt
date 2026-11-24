package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/** Visual animation pose for a dungeon hero sprite. */
enum class HeroPose {
    Idle,
    Walk,
    Attack,
    Dash,
    Hurt,
    Dead,
}

/**
 * Deterministic animation state machine selecting [HeroPose] and sprite frame index each tick.
 */
class HeroAnimationState {
    var pose: HeroPose = HeroPose.Idle
        private set

    var stateElapsed: Float = 0f
        private set

    private var attackTimer: Float = 0f
    private var hurtTimer: Float = 0f

    /** Triggers a brief attack pose override. */
    fun triggerAttack(durationSeconds: Float = 0.18f) {
        attackTimer = maxOf(attackTimer, durationSeconds)
    }

    /** Triggers a brief hurt recoil pose override. */
    fun triggerHurt(durationSeconds: Float = 0.22f) {
        hurtTimer = maxOf(hurtTimer, durationSeconds)
    }

    /** Updates timers and resolves the active [HeroPose] by priority. */
    fun update(hero: HeroState, isDashing: Boolean, deltaSeconds: Float) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (attackTimer > 0f) attackTimer = (attackTimer - dt).coerceAtLeast(0f)
        if (hurtTimer > 0f) hurtTimer = (hurtTimer - dt).coerceAtLeast(0f)

        val moving = hypot(hero.vx.toDouble(), hero.vy.toDouble()) > 12.0
        val nextPose = when {
            !hero.isAlive -> HeroPose.Dead
            hurtTimer > 0f -> HeroPose.Hurt
            isDashing -> HeroPose.Dash
            attackTimer > 0f -> HeroPose.Attack
            moving -> HeroPose.Walk
            else -> HeroPose.Idle
        }

        if (nextPose != pose) {
            pose = nextPose
            stateElapsed = 0f
        } else {
            stateElapsed += dt
        }
    }

    /** Returns the current sprite frame index for [frameCount] frames at [frameDurationSeconds]. */
    fun frameIndex(frameCount: Int, frameDurationSeconds: Float = 0.10f): Int {
        if (frameCount <= 1) return 0
        return ((stateElapsed / frameDurationSeconds.coerceAtLeast(0.01f)).toInt()) % frameCount
    }
}

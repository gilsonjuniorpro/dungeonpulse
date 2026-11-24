package dungeonpulse.ca.gameplay

/**
 * Tracks cooldown readiness and kill-refund acceleration for a hero's special skill.
 */
class SpecialCooldownTracker(
    val cooldownSeconds: Float,
    private val killRefundSeconds: Float = 0.65f,
) {
    /** Seconds remaining until ready (`0f` = ready). */
    var remainingSeconds: Float = 0f
        private set

    /** True when the special can be cast immediately. */
    val isReady: Boolean get() = remainingSeconds <= 0f

    /** Normalized 0..1 charge progress for HUD radial/bar gauges. */
    val readyFraction: Float
        get() = if (cooldownSeconds <= 0f) 1f else (1f - remainingSeconds / cooldownSeconds).coerceIn(0f, 1f)

    /** Consumes the ready state and starts cooldown. Returns false when not ready. */
    fun consume(): Boolean {
        if (!isReady) return false
        remainingSeconds = cooldownSeconds.coerceAtLeast(0f)
        return true
    }

    /** Refunds cooldown when the hero defeats an enemy. */
    fun onEnemyKilled(multiplier: Float = 1f) {
        if (remainingSeconds > 0f) {
            remainingSeconds = (remainingSeconds - killRefundSeconds * multiplier).coerceAtLeast(0f)
        }
    }

    /** Advances cooldown timer. */
    fun update(deltaSeconds: Float) {
        if (remainingSeconds > 0f) {
            remainingSeconds = (remainingSeconds - deltaSeconds.coerceAtLeast(0f)).coerceAtLeast(0f)
        }
    }
}

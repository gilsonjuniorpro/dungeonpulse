package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.motion.Ease
import kotlin.math.sin

/**
 * Parabolic loot-pop interpolation using Pulse [Ease.BackOut] for chest bursts.
 */
class LootPopMotion(
    private val startX: Float,
    private val startY: Float,
    private val endX: Float,
    private val endY: Float,
    private val arcHeight: Float = 26f,
    private val durationSeconds: Float = 0.36f,
) {
    private var elapsed: Float = 0f

    var currentX: Float = startX
        private set

    var currentY: Float = startY
        private set

    val isFinished: Boolean get() = elapsed >= durationSeconds

    fun update(deltaSeconds: Float) {
        elapsed = (elapsed + deltaSeconds.coerceAtLeast(0f)).coerceAtMost(durationSeconds)
        val t = (elapsed / durationSeconds.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val eased = Ease.BackOut.interpolate(t)
        val lift = sin(t * Math.PI).toFloat() * arcHeight
        currentX = startX + (endX - startX) * eased
        currentY = startY + (endY - startY) * t - lift
    }
}

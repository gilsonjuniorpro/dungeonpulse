package dungeonpulse.ca.gameplay

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Directional melee attack arc in world space.
 *
 * @property originX hero center X
 * @property originY hero center Y
 * @property angleDegrees center swing angle in degrees (`-180..180`)
 * @property radius maximum reach from origin
 * @property sweepDegrees full angular width of the slash (e.g. 110f for Vanguard cleave)
 */
data class MeleeHitbox(
    val originX: Float,
    val originY: Float,
    val angleDegrees: Float,
    val radius: Float,
    val sweepDegrees: Float,
) {
    /** Returns true when a circular target at ([targetX], [targetY]) with [targetRadius] intersects this arc. */
    fun overlapsCircle(targetX: Float, targetY: Float, targetRadius: Float): Boolean {
        val dx = targetX - originX
        val dy = targetY - originY
        val distance = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (distance > radius + targetRadius) return false
        if (distance <= targetRadius + 2f) return true
        if (sweepDegrees >= 359.5f) return true

        val targetAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        val delta = shortestAngleDifferenceDegrees(angleDegrees, targetAngle)
        val angularPadding = Math.toDegrees(atan2(targetRadius.toDouble(), distance.toDouble())).toFloat()
        return abs(delta) <= sweepDegrees * 0.5f + angularPadding
    }

    companion object {
        /** Signed shortest angular distance in degrees (`-180..180`). */
        fun shortestAngleDifferenceDegrees(fromDegrees: Float, toDegrees: Float): Float {
            var diff = (toDegrees - fromDegrees) % 360f
            if (diff > 180f) diff -= 360f
            if (diff < -180f) diff += 360f
            return diff
        }
    }
}

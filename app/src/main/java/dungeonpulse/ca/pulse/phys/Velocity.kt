/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.phys

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.sqrt

/**
 * Integrates velocity and acceleration onto a node. Not a full physics world — just motion.
 *
 * Attach with `node.addUpdater(velocity)`. Set [velocityX]/[velocityY] or [accelerationX],
 * optionally [maxSpeed], [drag], and [angularVelocity].
 *
 * Typical use:
 * ```
 * val body = Velocity(ship)
 * body.setVelocity(120f, 0f)
 * body.drag = 0.4f
 * ship.addUpdater(body)
 * ```
 *
 * @param node node whose position and rotation are written each update
 */
class Velocity(
    val node: Node,
) : Updatable {
    /** When false, [update] does nothing. */
    var isEnabled: Boolean = true

    /** Horizontal speed in pixels per second. */
    var velocityX: Float = 0f

    /** Vertical speed in pixels per second. */
    var velocityY: Float = 0f

    /** Horizontal acceleration in pixels per second squared. */
    var accelerationX: Float = 0f

    /** Vertical acceleration in pixels per second squared. */
    var accelerationY: Float = 0f

    /** Rotation speed in degrees per second. */
    var angularVelocity: Float = 0f

    /** Maximum linear speed; [Float.POSITIVE_INFINITY] means unlimited. */
    var maxSpeed: Float = Float.POSITIVE_INFINITY

    /** Linear drag per second, 0 means no drag. */
    var drag: Float = 0f

    /**
     * Sets both velocity components.
     *
     * @param x horizontal speed
     * @param y vertical speed
     */
    fun setVelocity(x: Float, y: Float) {
        velocityX = x
        velocityY = y
    }

    /**
     * Sets both acceleration components.
     *
     * @param x horizontal acceleration
     * @param y vertical acceleration
     */
    fun setAcceleration(x: Float, y: Float) {
        accelerationX = x
        accelerationY = y
    }

    /**
     * Adds to the current acceleration.
     *
     * @param x horizontal acceleration to add
     * @param y vertical acceleration to add
     */
    fun addAcceleration(x: Float, y: Float) {
        accelerationX += x
        accelerationY += y
    }

    /** Clears velocity, acceleration, and spin. */
    fun stop() {
        velocityX = 0f
        velocityY = 0f
        accelerationX = 0f
        accelerationY = 0f
        angularVelocity = 0f
    }

    override fun update(deltaSeconds: Float) {
        if (!isEnabled) return
        velocityX += accelerationX * deltaSeconds
        velocityY += accelerationY * deltaSeconds
        if (drag > 0f) {
            val factor = (1f - drag * deltaSeconds).coerceAtLeast(0f)
            velocityX *= factor
            velocityY *= factor
        }
        if (maxSpeed.isFinite()) {
            val speed = sqrt(velocityX * velocityX + velocityY * velocityY)
            if (speed > maxSpeed && speed > 0f) {
                val scale = maxSpeed / speed
                velocityX *= scale
                velocityY *= scale
            }
        }
        if (velocityX != 0f || velocityY != 0f) {
            node.setPosition(node.x + velocityX * deltaSeconds, node.y + velocityY * deltaSeconds)
        }
        if (angularVelocity != 0f) {
            node.rotation += angularVelocity * deltaSeconds
        }
    }
}

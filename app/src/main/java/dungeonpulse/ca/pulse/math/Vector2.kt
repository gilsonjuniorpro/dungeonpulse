/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Mutable two-dimensional vector used for positions, velocities, and offsets.
 *
 * Values are in the same units as the scene (pixels unless the game remaps them). Methods
 * mutate and return `this` so you can chain `set(1f, 0f).rotate(90f).limit(200f)`.
 *
 * Typical use:
 * ```
 * val heading = Vector2.fromAngle(ship.rotation, length = 1f)
 * ship.x += heading.x * speed * deltaSeconds
 * ```
 */
class Vector2(
    /** Horizontal component. */
    var x: Float = 0f,
    /** Vertical component, y-down like the Android screen. */
    var y: Float = 0f,
) {
    /**
     * Overwrites both components and returns this instance for chaining.
     *
     * @param x new horizontal component
     * @param y new vertical component
     */
    fun set(x: Float, y: Float): Vector2 {
        this.x = x
        this.y = y
        return this
    }

    /**
     * Copies both components from [other] into this vector.
     *
     * @param other source vector
     */
    fun set(other: Vector2): Vector2 = set(other.x, other.y)

    /**
     * Adds [x] and [y] to this vector.
     *
     * @param x horizontal delta
     * @param y vertical delta
     */
    fun add(x: Float, y: Float): Vector2 {
        this.x += x
        this.y += y
        return this
    }

    /**
     * Adds [other] to this vector component-wise.
     *
     * @param other vector to add
     */
    fun add(other: Vector2): Vector2 = add(other.x, other.y)

    /**
     * Subtracts [other] from this vector component-wise.
     *
     * @param other vector to subtract
     */
    fun subtract(other: Vector2): Vector2 {
        x -= other.x
        y -= other.y
        return this
    }

    /**
     * Multiplies both components by [factor].
     *
     * @param factor scale applied to x and y
     */
    fun scale(factor: Float): Vector2 {
        x *= factor
        y *= factor
        return this
    }

    /** Euclidean length of this vector. */
    fun length(): Float = sqrt(x * x + y * y)

    /** Squared length, cheaper when only comparing distances. */
    fun lengthSquared(): Float = x * x + y * y

    /**
     * Distance to [other].
     *
     * @param other other vector
     */
    fun dst(other: Vector2): Float = dst(other.x, other.y)

    /**
     * Distance to ([x], [y]).
     *
     * @param x other X
     * @param y other Y
     */
    fun dst(x: Float, y: Float): Float {
        val deltaX = this.x - x
        val deltaY = this.y - y
        return sqrt(deltaX * deltaX + deltaY * deltaY)
    }

    /**
     * Squared distance to [other].
     *
     * @param other other vector
     */
    fun dst2(other: Vector2): Float {
        val deltaX = x - other.x
        val deltaY = y - other.y
        return deltaX * deltaX + deltaY * deltaY
    }

    /**
     * Dot product with [other].
     *
     * @param other other vector
     */
    fun dot(other: Vector2): Float = x * other.x + y * other.y

    /**
     * Linearly interpolates this vector toward [target].
     *
     * @param target end vector
     * @param fraction blend factor, typically 0..1
     */
    fun lerp(target: Vector2, fraction: Float): Vector2 {
        x += (target.x - x) * fraction
        y += (target.y - y) * fraction
        return this
    }

    /**
     * Caps length at [maxLength]. A zero vector is left unchanged.
     *
     * @param maxLength maximum allowed length
     */
    fun limit(maxLength: Float): Vector2 {
        val squared = lengthSquared()
        val maxSquared = maxLength * maxLength
        if (squared > maxSquared && squared > 0f) {
            scale(maxLength / sqrt(squared))
        }
        return this
    }

    /**
     * Sets length to [length]. A zero vector is left unchanged.
     *
     * @param length desired magnitude
     */
    fun setLength(length: Float): Vector2 {
        val current = this.length()
        if (current > 0f) scale(length / current)
        return this
    }

    /**
     * Rotates this vector by [degrees] around the origin.
     *
     * @param degrees rotation, +X toward +Y
     */
    fun rotate(degrees: Float): Vector2 {
        val radians = Math.toRadians(degrees.toDouble())
        val cos = cos(radians).toFloat()
        val sin = sin(radians).toFloat()
        val nextX = x * cos - y * sin
        val nextY = x * sin + y * cos
        x = nextX
        y = nextY
        return this
    }

    /**
     * Returns true when both components are within [tolerance] of zero.
     *
     * @param tolerance allowed absolute difference
     */
    fun isZero(tolerance: Float = 0.000001f): Boolean =
        kotlin.math.abs(x) <= tolerance && kotlin.math.abs(y) <= tolerance

    /**
     * Returns true when this vector matches [other] within [tolerance].
     *
     * @param other other vector
     * @param tolerance allowed absolute difference
     */
    fun epsilonEquals(other: Vector2, tolerance: Float = 0.000001f): Boolean =
        kotlin.math.abs(x - other.x) <= tolerance && kotlin.math.abs(y - other.y) <= tolerance

    /**
     * Scales this vector to length 1. A zero vector is left unchanged.
     *
     * @return this instance
     */
    fun normalize(): Vector2 {
        val length = length()
        if (length > 0f) {
            x /= length
            y /= length
        }
        return this
    }

    /** Angle of this vector in degrees, measured from +X toward +Y. */
    fun angleDegrees(): Float = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()

    /** Returns a new vector with the same components. */
    fun copy(): Vector2 = Vector2(x, y)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Vector2) return false
        return x == other.x && y == other.y
    }

    override fun hashCode(): Int = 31 * x.hashCode() + y.hashCode()

    override fun toString(): String = "Vector2($x, $y)"

    companion object {
        /**
         * Builds a vector of [length] pointing at [degrees] from the +X axis.
         *
         * @param degrees heading in degrees
         * @param length desired magnitude
         */
        fun fromAngle(degrees: Float, length: Float = 1f): Vector2 {
            val radians = Math.toRadians(degrees.toDouble())
            return Vector2((cos(radians) * length).toFloat(), (sin(radians) * length).toFloat())
        }

        /**
         * Linearly interpolates from [from] to [to] by [fraction] into [out].
         *
         * @param from start vector
         * @param to end vector
         * @param fraction blend factor, clamped to 0..1
         * @param out destination, reused to avoid allocations
         */
        fun lerp(from: Vector2, to: Vector2, fraction: Float, out: Vector2 = Vector2()): Vector2 {
            val t = fraction.coerceIn(0f, 1f)
            return out.set(
                from.x + (to.x - from.x) * t,
                from.y + (to.y - from.y) * t,
            )
        }
    }
}

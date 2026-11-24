/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Fast math helpers used every frame: lerp, clamp, wrap, powers of two, and degrees.
 *
 * Prefer these over allocating extra objects in `update`. Angles in Pulse are degrees unless
 * a function name says radians.
 *
 * Typical use:
 * ```
 * val t = MathUtils.clamp(health / maxHealth, 0f, 1f)
 * node.x = MathUtils.lerp(fromX, toX, t)
 * val wrapped = MathUtils.wrap(angle, 0f, 360f)
 * ```
 */
object MathUtils {
    /** Degrees in a full turn. */
    const val DEGREES_IN_CIRCLE = 360f

    /** Float equality tolerance used by [isEqual]. */
    const val FLOAT_ROUNDING_ERROR = 0.000001f

    private const val DEGREES_TO_RADIANS = (PI / 180.0).toFloat()
    private const val RADIANS_TO_DEGREES = (180.0 / PI).toFloat()

    /**
     * Linearly interpolates from [from] to [to].
     *
     * @param from start value
     * @param to end value
     * @param fraction blend factor, typically 0..1
     */
    fun lerp(from: Float, to: Float, fraction: Float): Float = from + (to - from) * fraction

    /**
     * Clamps [value] into [[minimum], [maximum]].
     *
     * @param value input
     * @param minimum inclusive lower bound
     * @param maximum inclusive upper bound
     */
    fun clamp(value: Float, minimum: Float, maximum: Float): Float =
        value.coerceIn(minimum, maximum)

    /**
     * Clamps [value] into [[minimum], [maximum]].
     */
    fun clamp(value: Int, minimum: Int, maximum: Int): Int = value.coerceIn(minimum, maximum)

    /**
     * Returns true when [a] and [b] differ by less than [tolerance].
     *
     * @param a first value
     * @param b second value
     * @param tolerance allowed absolute difference
     */
    fun isEqual(a: Float, b: Float, tolerance: Float = FLOAT_ROUNDING_ERROR): Boolean =
        abs(a - b) <= tolerance

    /**
     * Wraps [value] into [[minimum], [maximum]).
     *
     * @param value input
     * @param minimum inclusive lower bound
     * @param maximum exclusive upper bound
     */
    fun wrap(value: Float, minimum: Float, maximum: Float): Float {
        val range = maximum - minimum
        if (range == 0f) return minimum
        var result = (value - minimum) % range
        if (result < 0f) result += range
        return result + minimum
    }

    /**
     * Converts [degrees] to radians.
     *
     * @param degrees angle in degrees
     */
    fun degreesToRadians(degrees: Float): Float = degrees * DEGREES_TO_RADIANS

    /**
     * Converts [radians] to degrees.
     *
     * @param radians angle in radians
     */
    fun radiansToDegrees(radians: Float): Float = radians * RADIANS_TO_DEGREES

    /**
     * Cosine of [degrees].
     *
     * @param degrees angle in degrees
     */
    fun cosDegrees(degrees: Float): Float = cos(degreesToRadians(degrees).toDouble()).toFloat()

    /**
     * Sine of [degrees].
     *
     * @param degrees angle in degrees
     */
    fun sinDegrees(degrees: Float): Float = sin(degreesToRadians(degrees).toDouble()).toFloat()

    /**
     * Next power of two greater than or equal to [value]. Returns 1 for non-positive input.
     *
     * @param value any integer
     */
    fun nextPowerOfTwo(value: Int): Int {
        if (value < 1) return 1
        var v = value - 1
        v = v or (v ushr 1)
        v = v or (v ushr 2)
        v = v or (v ushr 4)
        v = v or (v ushr 8)
        v = v or (v ushr 16)
        return v + 1
    }

    /**
     * Returns true when [value] is a power of two.
     *
     * @param value integer to test
     */
    fun isPowerOfTwo(value: Int): Boolean = value > 0 && (value and (value - 1)) == 0

    /**
     * Floor of [value] as Int.
     *
     * @param value input
     */
    fun floor(value: Float): Int = floor(value.toDouble()).toInt()

    /**
     * Ceiling of [value] as Int.
     *
     * @param value input
     */
    fun ceil(value: Float): Int = ceil(value.toDouble()).toInt()

    /**
     * Random float in [[minimum], [maximum]).
     *
     * @param minimum inclusive lower bound
     * @param maximum exclusive upper bound
     * @param random source of randomness
     */
    fun random(minimum: Float, maximum: Float, random: Random = Random.Default): Float =
        minimum + random.nextFloat() * (maximum - minimum)

    /**
     * Random int in [[minimum], [maximum]].
     *
     * @param minimum inclusive lower bound
     * @param maximum inclusive upper bound
     * @param random source of randomness
     */
    fun random(minimum: Int, maximum: Int, random: Random = Random.Default): Int {
        if (maximum <= minimum) return minimum
        return minimum + random.nextInt(maximum - minimum + 1)
    }

    /**
     * Triangular-distributed random float in [[minimum], [maximum]], peaking at the midpoint.
     *
     * @param minimum inclusive lower bound
     * @param maximum inclusive upper bound
     * @param random source of randomness
     */
    fun randomTriangular(minimum: Float, maximum: Float, random: Random = Random.Default): Float {
        val mode = (minimum + maximum) * 0.5f
        val u = random.nextFloat()
        val range = maximum - minimum
        if (range == 0f) return minimum
        return if (u <= (mode - minimum) / range) {
            minimum + sqrt(u * range * (mode - minimum))
        } else {
            maximum - sqrt((1f - u) * range * (maximum - mode))
        }
    }

    /**
     * Natural log of 2, useful when converting between log bases.
     */
    val LN2: Float = ln(2.0).toFloat()

    /**
     * Rounds [value] to the nearest int.
     *
     * @param value input
     */
    fun round(value: Float): Int = value.roundToInt()
}

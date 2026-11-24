/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.pool

/**
 * An object that can be reset before returning to a [Pool].
 *
 * Implement [reset] to clear fields. [Pool.recycle] calls it for you.
 *
 * Typical use:
 * ```
 * class Shot : Poolable {
 *     var x = 0f
 *     override fun reset() { x = 0f }
 * }
 * ```
 */
fun interface Poolable {
    /** Restores default state so the instance can be reused. */
    fun reset()
}

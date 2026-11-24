/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.loop

/**
 * Converts wall-clock nanoseconds into a clamped simulation delta, in seconds.
 *
 * The first [advance] after [reset] returns 0 so the opening frame does not jump.
 * [Pulse] owns a clock; construct your own only in tests or a custom host.
 *
 * Typical use:
 * ```
 * val clock = FrameClock(maxDeltaSeconds = 0.25f)
 * clock.reset()
 * val deltaSeconds = clock.advance(System.nanoTime())
 * ```
 *
 * @param maxDeltaSeconds ceiling applied to a single frame, avoiding a spiral of death after a stall
 * @param smoothing 0 disables averaging; values toward 1 blend successive deltas
 */
class FrameClock(
    private val maxDeltaSeconds: Float = 0.25f,
    private val smoothing: Float = 0f,
) {
    private var lastNanos: Long = UNSET
    private var smoothedSeconds: Float = 0f

    /** Last delta returned by [advance], after clamp and optional smoothing. */
    var lastDeltaSeconds: Float = 0f
        private set

    /**
     * Returns seconds elapsed since the previous call, clamped to [maxDeltaSeconds].
     *
     * @param nowNanos current wall-clock time from `System.nanoTime()`
     */
    fun advance(nowNanos: Long): Float {
        if (lastNanos == UNSET) {
            lastNanos = nowNanos
            return 0f
        }
        val raw = (nowNanos - lastNanos) / NANOS_PER_SECOND
        lastNanos = nowNanos
        val clamped = raw.coerceIn(0f, maxDeltaSeconds)
        lastDeltaSeconds = if (smoothing <= 0f) {
            clamped
        } else {
            val factor = smoothing.coerceIn(0f, 0.99f)
            smoothedSeconds = if (smoothedSeconds == 0f) {
                clamped
            } else {
                smoothedSeconds * factor + clamped * (1f - factor)
            }
            smoothedSeconds
        }
        return lastDeltaSeconds
    }

    /** Forgets the last sample so the next [advance] starts a new timeline. */
    fun reset() {
        lastNanos = UNSET
        smoothedSeconds = 0f
        lastDeltaSeconds = 0f
    }

    companion object {
        private const val UNSET = -1L

        /** Nanoseconds in one second. */
        const val NANOS_PER_SECOND = 1_000_000_000f
    }
}

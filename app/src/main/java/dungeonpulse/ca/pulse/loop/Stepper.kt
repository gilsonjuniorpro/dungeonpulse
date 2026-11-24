/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.loop

/**
 * Turns a raw frame delta into one or more simulation updates.
 *
 * Set this on [dungeonpulse.ca.pulse.config.PulseSettings.stepper]. [VariableStep] is the default
 * (one update per frame). Use [FixedStep] for deterministic physics, [LimitStep] to cap catch-up.
 */
fun interface Stepper {
    /**
     * Consumes [deltaSeconds] of real time and invokes [onUpdate] for each simulation step.
     *
     * @param deltaSeconds seconds since the last frame
     * @param onUpdate callback that receives the simulation step length
     */
    fun consume(deltaSeconds: Float, onUpdate: (Float) -> Unit)
}

/**
 * One simulation update per frame, using the real (clamped) delta.
 *
 * Default stepper. Good for most arcade movement when you scale speeds by `deltaSeconds`.
 */
object VariableStep : Stepper {
    override fun consume(deltaSeconds: Float, onUpdate: (Float) -> Unit) {
        if (deltaSeconds > 0f) onUpdate(deltaSeconds)
    }
}

/**
 * Runs a fixed-length update as many times as needed to catch up.
 *
 * Extra leftover time is kept for the next frame so the simulation stays stable.
 * Use this when collisions or AI should not depend on the display refresh rate.
 *
 * Typical use:
 * ```
 * PulseSettings(camera, fit, stepper = FixedStep(60))
 * ```
 *
 * @param ticksPerSecond number of simulation steps per second
 */
class FixedStep(
    ticksPerSecond: Int,
) : Stepper {
    private val stepSeconds = 1f / ticksPerSecond.coerceAtLeast(1)

    /** Unused time carried into the next frame. */
    var leftoverSeconds: Float = 0f
        private set

    /** Blend 0..1 between the last completed step and the next, for interpolated drawing. */
    val alpha: Float get() = leftoverSeconds / stepSeconds

    override fun consume(deltaSeconds: Float, onUpdate: (Float) -> Unit) {
        leftoverSeconds += deltaSeconds
        var catchUp = 0
        while (leftoverSeconds >= stepSeconds && catchUp < MAX_CATCH_UP) {
            onUpdate(stepSeconds)
            leftoverSeconds -= stepSeconds
            catchUp++
        }
    }

    companion object {
        private const val MAX_CATCH_UP = 8
    }
}

/**
 * At most [framesPerSecond] updates per second. Surplus time is dropped instead of catching up.
 *
 * Use this when a stall should skip simulation rather than replay several ticks at once.
 *
 * @param framesPerSecond maximum simulation updates per second
 */
class LimitStep(
    framesPerSecond: Float,
) : Stepper {
    private val minDeltaSeconds = 1f / framesPerSecond.coerceAtLeast(1f)
    private var leftoverSeconds = 0f

    override fun consume(deltaSeconds: Float, onUpdate: (Float) -> Unit) {
        leftoverSeconds += deltaSeconds
        if (leftoverSeconds >= minDeltaSeconds) {
            onUpdate(minDeltaSeconds)
            leftoverSeconds = 0f
        }
    }
}

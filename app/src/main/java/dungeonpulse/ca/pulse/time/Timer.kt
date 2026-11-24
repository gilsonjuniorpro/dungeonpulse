/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.time

import dungeonpulse.ca.pulse.Updatable

/**
 * Fires [onFire] after [delaySeconds]. Set [isRepeating] to keep firing.
 *
 * Add it to a node or [Pulse.addSystem]. [reset] restarts the countdown; [isArmed] pauses it.
 *
 * Typical use:
 * ```
 * pulse.addSystem(Timer(1f, isRepeating = true) { spawnEnemy() })
 * ```
 *
 * @param delaySeconds wait time before the first fire
 * @param isRepeating when true, the timer restarts instead of disarming
 * @param onFire callback invoked when the delay elapses
 */
class Timer(
    var delaySeconds: Float,
    var isRepeating: Boolean = false,
    var onFire: () -> Unit,
) : Updatable {
    /** Seconds accumulated toward [delaySeconds]. */
    var elapsed: Float = 0f
        private set

    /** When false, [update] does nothing. */
    var isArmed: Boolean = true

    /** How many times [onFire] has run since the last [reset]. */
    var fireCount: Int = 0
        private set

    override fun update(deltaSeconds: Float) {
        if (!isArmed) return
        elapsed += deltaSeconds
        if (elapsed >= delaySeconds) {
            onFire()
            fireCount++
            if (isRepeating) {
                elapsed -= delaySeconds
            } else {
                isArmed = false
            }
        }
    }

    /** Restores elapsed time, arming, and fire count. */
    fun reset() {
        elapsed = 0f
        isArmed = true
        fireCount = 0
    }
}

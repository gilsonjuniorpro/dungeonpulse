package dungeonpulse.ca.gameplay

/**
 * Tracks timed kill chains and derives the active score multiplier.
 */
class ComboTracker(
    private val windowSeconds: Float = 3.5f,
    private val maxMultiplier: Float = 4.0f,
) {
    /** Active chain kill count. */
    var count: Int = 0
        private set

    /** Highest combo reached during the run. */
    var peakCount: Int = 0
        private set

    /** Remaining seconds before the combo expires. */
    var remainingSeconds: Float = 0f
        private set

    /** Current score multiplier (`1.0f..maxMultiplier`). */
    val multiplier: Float
        get() = (1f + (count - 1).coerceAtLeast(0) * 0.25f).coerceAtMost(maxMultiplier)

    /** Records an enemy defeat, extending the combo window and updating [peakCount]. */
    fun registerKill() {
        count++
        if (count > peakCount) peakCount = count
        remainingSeconds = windowSeconds
    }

    /** Advances decay timer and clears [count] when expired. */
    fun update(deltaSeconds: Float) {
        if (count <= 0) return
        remainingSeconds -= deltaSeconds.coerceAtLeast(0f)
        if (remainingSeconds <= 0f) {
            count = 0
            remainingSeconds = 0f
        }
    }
}

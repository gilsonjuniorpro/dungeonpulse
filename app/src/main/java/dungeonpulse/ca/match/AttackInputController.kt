package dungeonpulse.ca.match

/**
 * Tracks primary attack input with short tap buffering and hold-to-repeat support.
 */
class AttackInputController(
    private val bufferWindowSeconds: Float = 0.12f,
) {
    /** True while the attack button or key is held down. */
    var isHeld: Boolean = false
        private set

    private var bufferedSeconds: Float = 0f

    /** Called on attack button press. */
    fun onPress() {
        isHeld = true
        bufferedSeconds = bufferWindowSeconds
    }

    /** Called on attack button release. */
    fun onRelease() {
        isHeld = false
    }

    /** Advances buffer decay timer. */
    fun update(deltaSeconds: Float) {
        if (bufferedSeconds > 0f) {
            bufferedSeconds = (bufferedSeconds - deltaSeconds.coerceAtLeast(0f)).coerceAtLeast(0f)
        }
    }

    /** Returns true when an attack should fire this tick, consuming any pending tap buffer. */
    fun shouldFireAndConsumeBuffer(): Boolean {
        if (isHeld) {
            bufferedSeconds = 0f
            return true
        }
        if (bufferedSeconds > 0f) {
            bufferedSeconds = 0f
            return true
        }
        return false
    }
}

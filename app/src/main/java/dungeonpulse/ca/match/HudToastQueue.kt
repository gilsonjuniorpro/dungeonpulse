package dungeonpulse.ca.match

/** Semantic category for localized HUD callout banners. */
enum class HudToastKind {
    RoomClear,
    LootPickup,
    KeyFound,
    DoorLocked,
    BossIncoming,
}

/** One queued HUD notification with optional numeric payload (e.g. credits gained). */
data class HudToast(
    val kind: HudToastKind,
    val amount: Int = 0,
    val durationSeconds: Float = 1.8f,
)

/**
 * Timed FIFO queue feeding the Android localized HUD callout strip.
 */
class HudToastQueue(
    private val maxQueued: Int = 6,
) {
    private val pending = ArrayDeque<HudToast>()

    /** Currently visible toast, or null when idle. */
    var active: HudToast? = null
        private set

    /** Remaining display seconds for [active]. */
    var activeRemainingSeconds: Float = 0f
        private set

    /** Enqueues [toast], promoting it immediately if nothing is displayed. */
    fun push(toast: HudToast) {
        if (active == null) {
            active = toast
            activeRemainingSeconds = toast.durationSeconds
            return
        }
        if (pending.size >= maxQueued) {
            pending.removeFirst()
        }
        pending.addLast(toast)
    }

    /** Advances active toast timer and promotes the next queued toast upon expiry. */
    fun update(deltaSeconds: Float) {
        if (active == null) return
        activeRemainingSeconds -= deltaSeconds.coerceAtLeast(0f)
        if (activeRemainingSeconds <= 0f) {
            val next = pending.removeFirstOrNull()
            active = next
            activeRemainingSeconds = next?.durationSeconds ?: 0f
        }
    }
}

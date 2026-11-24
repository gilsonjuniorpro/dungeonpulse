package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/** Boss-room exit portal that unlocks when the floor boss is defeated. */
class ExitPortalEntity(
    val x: Float,
    val y: Float,
    private val triggerRadius: Float = 36f,
) {
    var isUnlocked: Boolean = false
        private set

    fun unlock() {
        isUnlocked = true
    }

    fun isEnteredBy(heroX: Float, heroY: Float): Boolean {
        if (!isUnlocked) return false
        return hypot((heroX - x).toDouble(), (heroY - y).toDouble()) <= triggerRadius
    }
}

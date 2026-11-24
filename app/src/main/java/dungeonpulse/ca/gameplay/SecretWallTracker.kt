package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/** One hidden cracked-stone wall location on a dungeon floor. */
data class SecretWallSpot(
    val id: Int,
    val x: Float,
    val y: Float,
    val bonusCredits: Int = 40,
)

/** Tracks discovery of hidden cracked walls during a floor run. */
class SecretWallTracker(
    private val spots: List<SecretWallSpot>,
) {
    private val discoveredIds = LinkedHashSet<Int>()

    val allSpots: List<SecretWallSpot> get() = spots
    val discoveredCount: Int get() = discoveredIds.size
    val totalSecrets: Int get() = spots.size

    fun isDiscovered(spotId: Int): Boolean = spotId in discoveredIds

    /** Checks whether a strike centered at ([hitX], [hitY]) with [radius] reveals a secret wall. */
    fun probeStrike(hitX: Float, hitY: Float, radius: Float): SecretWallSpot? {
        for (spot in spots) {
            if (spot.id in discoveredIds) continue
            if (hypot((spot.x - hitX).toDouble(), (spot.y - hitY).toDouble()) <= radius + 24f) {
                discoveredIds += spot.id
                return spot
            }
        }
        return null
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.LevelSpec

/** Pure star rating rule engine (`0..3` stars per campaign level). */
object StarRatingCalculator {
    fun calculate(
        spec: LevelSpec,
        victory: Boolean,
        elapsedSeconds: Float,
        damageTaken: Int,
        clearedRooms: Int,
        totalRooms: Int,
        secretsFound: Int,
    ): Int {
        if (!victory) return 0
        var stars = 1
        if (elapsedSeconds <= spec.parTimeSeconds || damageTaken <= spec.parDamageMax) {
            stars++
        }
        if (secretsFound > 0 || (totalRooms > 0 && clearedRooms >= totalRooms)) {
            stars++
        }
        return stars.coerceIn(1, 3)
    }
}

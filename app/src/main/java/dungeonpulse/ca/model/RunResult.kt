package dungeonpulse.ca.model

/**
 * Immutable outcome snapshot emitted by a completed dungeon run for result cards and Room persistence.
 */
data class RunResult(
    val levelId: Int,
    val heroId: HeroId,
    val victory: Boolean,
    val elapsedSeconds: Float,
    val clearedRooms: Int,
    val totalRooms: Int,
    val enemiesDefeated: Int,
    val damageTaken: Int,
    val peakCombo: Int,
    val secretsFound: Int,
    val score: Long,
    val creditsEarned: Int,
    val stars: Int,
    val isDailyChallenge: Boolean = false,
    val difficultyId: String = "normal",
) {
    /** True when the player won without taking any damage. */
    val isFlawless: Boolean get() = victory && damageTaken == 0

    /** True when every room on the floor was cleared. */
    val isFullClear: Boolean get() = victory && totalRooms > 0 && clearedRooms >= totalRooms
}

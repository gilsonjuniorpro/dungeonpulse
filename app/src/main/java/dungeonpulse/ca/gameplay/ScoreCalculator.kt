package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.LevelSpec

/** Pure score calculator for end-of-run result cards and local leaderboards. */
object ScoreCalculator {
    fun calculate(
        spec: LevelSpec,
        victory: Boolean,
        clearedRooms: Int,
        enemiesDefeated: Int,
        peakCombo: Int,
        elapsedSeconds: Float,
        damageTaken: Int,
        secretsFound: Int,
    ): Long {
        var score = clearedRooms * 150L + enemiesDefeated * 65L + peakCombo * 90L + secretsFound * 250L
        if (victory) {
            score += 600L + spec.id * 100L
            val timeSaved = (spec.parTimeSeconds - elapsedSeconds.toInt()).coerceAtLeast(0)
            score += timeSaved * 12L
            if (damageTaken == 0) {
                score += 750L
            }
        }
        return score.coerceAtLeast(0L)
    }
}

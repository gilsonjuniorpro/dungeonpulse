package dungeonpulse.ca.gameplay

/** Per-level enemy scaling multipliers for levels 1..15. */
data class LevelScaleFactors(
    val hpMultiplier: Float,
    val damageMultiplier: Float,
    val speedMultiplier: Float,
)

/** Monotonic campaign scaling curve from Crypt (1) to Void Vault (15). */
object LevelDifficultyScaler {
    fun forLevel(levelId: Int): LevelScaleFactors {
        val depth = (levelId.coerceIn(1, 15) - 1)
        return LevelScaleFactors(
            hpMultiplier = 1f + depth * 0.09f,
            damageMultiplier = 1f + depth * 0.055f,
            speedMultiplier = 1f + depth * 0.02f,
        )
    }
}

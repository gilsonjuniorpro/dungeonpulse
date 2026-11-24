package dungeonpulse.ca.model

/** Campaign difficulty tiers; Hard and Insane unlock after conquering level 15. */
enum class DifficultyMode(
    val wireId: String,
    val enemyHpMultiplier: Float,
    val enemySpeedMultiplier: Float,
    val enemyDamageMultiplier: Float,
    val creditMultiplier: Float,
    val extraElitesPerRoom: Int,
) {
    Normal("normal", 1.0f, 1.0f, 1.0f, 1.0f, 0),
    Hard("hard", 1.35f, 1.12f, 1.25f, 1.45f, 1),
    Insane("insane", 1.75f, 1.24f, 1.55f, 2.0f, 2);

    fun isUnlocked(level15Cleared: Boolean): Boolean =
        this == Normal || level15Cleared

    companion object {
        fun fromWireId(id: String?): DifficultyMode =
            entries.firstOrNull { it.wireId.equals(id?.trim(), ignoreCase = true) } ?: Normal
    }
}

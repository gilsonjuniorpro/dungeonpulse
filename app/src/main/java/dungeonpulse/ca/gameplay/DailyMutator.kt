package dungeonpulse.ca.gameplay

/** Rotating rule modifier active during a Daily Challenge vault run. */
enum class DailyMutator(
    val wireId: String,
    val title: String,
    val summary: String,
    val heroDamageMultiplier: Float = 1.0f,
    val heroHpMultiplier: Float = 1.0f,
    val enemySpeedMultiplier: Float = 1.0f,
    val lootMultiplier: Float = 1.0f,
    val lightRadiusMultiplier: Float = 1.0f,
) {
    GlassCannon(
        wireId = "glass_cannon",
        title = "Glass Cannon",
        summary = "+60% hero attack damage, -35% max HP.",
        heroDamageMultiplier = 1.6f,
        heroHpMultiplier = 0.65f,
    ),
    SwiftFoes(
        wireId = "swift_foes",
        title = "Swift Foes",
        summary = "Enemies move 25% faster; +40% credit drops.",
        enemySpeedMultiplier = 1.25f,
        lootMultiplier = 1.4f,
    ),
    DoubleLoot(
        wireId = "double_loot",
        title = "Gilded Vault",
        summary = "Double credits from every chest and enemy.",
        lootMultiplier = 2.0f,
    ),
    DarkCrypt(
        wireId = "dark_crypt",
        title = "Dim Torches",
        summary = "Shorter torch radius; +35% hero attack damage.",
        heroDamageMultiplier = 1.35f,
        lightRadiusMultiplier = 0.65f,
    );

    companion object {
        fun fromWireId(id: String?): DailyMutator? =
            entries.firstOrNull { it.wireId.equals(id?.trim(), ignoreCase = true) }
    }
}

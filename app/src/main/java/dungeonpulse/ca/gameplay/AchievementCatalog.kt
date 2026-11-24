package dungeonpulse.ca.gameplay

/** Unique identifiers for all 15 Dungeon Pulse achievements. */
enum class AchievementId(val wireId: String, val creditReward: Int) {
    FirstVaultClear("first_vault_clear", 50),
    CryptSlayer("crypt_slayer", 75),
    FungalSlayer("fungal_slayer", 90),
    ForgeSlayer("forge_slayer", 110),
    FrostSlayer("frost_slayer", 130),
    VoidConqueror("void_conqueror", 200),
    FlawlessVault("flawless_vault", 120),
    ComboMaster("combo_master", 80),
    SecretSeeker("secret_seeker", 75),
    Stars15("stars_15", 100),
    Stars30("stars_30", 160),
    Stars45("stars_45", 300),
    ArmoryPatron("armory_patron", 60),
    DailyChallenger("daily_challenger", 90),
    InsaneSurvivor("insane_survivor", 250);

    companion object {
        fun fromWireId(id: String): AchievementId? =
            entries.firstOrNull { it.wireId == id }
    }
}

/** Pure metadata for one achievement. */
data class AchievementSpec(
    val id: AchievementId,
    val title: String,
    val description: String,
    val creditReward: Int = id.creditReward,
)

/** Pure catalog of all 15 achievements. */
object AchievementCatalog {
    val all: List<AchievementSpec> = listOf(
        AchievementSpec(AchievementId.FirstVaultClear, "First Descent", "Clear your first dungeon vault."),
        AchievementSpec(AchievementId.CryptSlayer, "Crypt Slayer", "Defeat the Crypt Lord (Level 3)."),
        AchievementSpec(AchievementId.FungalSlayer, "Spore Breaker", "Defeat the Spore Matriarch (Level 6)."),
        AchievementSpec(AchievementId.ForgeSlayer, "Anvil Shatterer", "Defeat the Forge Colossus (Level 9)."),
        AchievementSpec(AchievementId.FrostSlayer, "Thaw Bringer", "Defeat the Frost Lich (Level 12)."),
        AchievementSpec(AchievementId.VoidConqueror, "Void Conqueror", "Conquer the Void Vault (Level 15)."),
        AchievementSpec(AchievementId.FlawlessVault, "Untouched", "Clear any vault without taking damage."),
        AchievementSpec(AchievementId.ComboMaster, "Relentless", "Reach a x10 kill combo in a single run."),
        AchievementSpec(AchievementId.SecretSeeker, "Hidden Runes", "Discover a secret alcove in a vault."),
        AchievementSpec(AchievementId.Stars15, "Rising Explorer", "Earn 15 total campaign stars."),
        AchievementSpec(AchievementId.Stars30, "Vault Veteran", "Earn 30 total campaign stars."),
        AchievementSpec(AchievementId.Stars45, "Master of the Vaults", "Earn all 45 campaign stars."),
        AchievementSpec(AchievementId.ArmoryPatron, "Forged Ready", "Purchase 5 total hero upgrades."),
        AchievementSpec(AchievementId.DailyChallenger, "Daily Ritual", "Complete a Daily Challenge floor."),
        AchievementSpec(AchievementId.InsaneSurvivor, "Insane Triumph", "Clear any vault on Insane difficulty."),
    )

    fun spec(id: AchievementId): AchievementSpec = all.first { it.id == id }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.math.RgbaColor

/** Cosmetic skin variant for a playable hero. */
data class HeroSkinSpec(
    val id: String,
    val heroId: HeroId,
    val displayName: String,
    val creditCost: Int,
    val requiredTotalStars: Int,
    val tint: RgbaColor,
) {
    val isDefault: Boolean get() = creditCost == 0 && requiredTotalStars == 0
}

/** Catalog of 9 gothic-tech hero skins (3 per hero). */
object HeroSkinCatalog {
    val all: List<HeroSkinSpec> = listOf(
        HeroSkinSpec("vanguard_default", HeroId.Vanguard, "Crypt Knight", 0, 0, RgbaColor(1f, 1f, 1f, 1f)),
        HeroSkinSpec("vanguard_bronze", HeroId.Vanguard, "Gilded Sentinel", 240, 0, RgbaColor(1f, 0.90f, 0.72f, 1f)),
        HeroSkinSpec("vanguard_astral", HeroId.Vanguard, "Astral Aegis", 0, 18, RgbaColor(0.75f, 0.96f, 1f, 1f)),

        HeroSkinSpec("shadow_default", HeroId.Shadow, "Vault Stalker", 0, 0, RgbaColor(1f, 1f, 1f, 1f)),
        HeroSkinSpec("shadow_ember", HeroId.Shadow, "Forge Whisper", 240, 0, RgbaColor(1f, 0.80f, 0.68f, 1f)),
        HeroSkinSpec("shadow_void", HeroId.Shadow, "Void Phantom", 0, 24, RgbaColor(0.72f, 0.88f, 1f, 1f)),

        HeroSkinSpec("arcane_default", HeroId.Arcane, "Rune Scholar", 0, 0, RgbaColor(1f, 1f, 1f, 1f)),
        HeroSkinSpec("arcane_frost", HeroId.Arcane, "Glacial Weaver", 260, 0, RgbaColor(0.76f, 0.92f, 1f, 1f)),
        HeroSkinSpec("arcane_archon", HeroId.Arcane, "Vault Archon", 0, 30, RgbaColor(0.68f, 1f, 0.94f, 1f)),
    )

    fun forHero(heroId: HeroId): List<HeroSkinSpec> = all.filter { it.heroId == heroId }

    fun defaultSkin(heroId: HeroId): HeroSkinSpec = forHero(heroId).first { it.isDefault }

    fun byId(id: String): HeroSkinSpec? = all.firstOrNull { it.id == id }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.LevelSpec

/** Pure 15-level campaign catalog organized across 5 gothic-tech biomes (3 levels each). */
object CampaignCatalog {
    const val TOTAL_LEVELS: Int = 15

    val levels: List<LevelSpec> = (1..TOTAL_LEVELS).map { id ->
        val biomeIdx = (id - 1) / 3
        val stage = ((id - 1) % 3) + 1
        val biome = BiomeKind.fromIndex(biomeIdx)
        val boss = BossCatalog.forBiomeIndex(biomeIdx).id
        LevelSpec(
            id = id,
            biome = biome,
            stageInBiome = stage,
            seed = 202600L + id * 137L,
            roomCount = (6 + biomeIdx + (stage - 1)).coerceAtMost(11),
            parTimeSeconds = 110 + biomeIdx * 20 + stage * 15,
            parDamageMax = 45 + biomeIdx * 10,
            secretCount = if (stage == 3) 2 else 1,
            bossId = boss,
            baseCreditReward = 65 + id * 18,
        )
    }

    fun level(id: Int): LevelSpec = levels[(id - 1).coerceIn(0, levels.lastIndex)]

    fun levelsForBiome(biome: BiomeKind): List<LevelSpec> = levels.filter { it.biome == biome }
}

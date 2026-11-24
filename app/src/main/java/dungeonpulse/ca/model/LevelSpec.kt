package dungeonpulse.ca.model

import dungeonpulse.ca.gameplay.BossId

/** Specification for one campaign dungeon level (`1..15`). */
data class LevelSpec(
    val id: Int,
    val biome: BiomeKind,
    val stageInBiome: Int,
    val seed: Long,
    val roomCount: Int,
    val parTimeSeconds: Int,
    val parDamageMax: Int,
    val secretCount: Int,
    val bossId: BossId,
    val baseCreditReward: Int,
)

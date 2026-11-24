package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.util.DungeonSeed

/** Deterministic daily vault specification derived from a calendar date key (`YYYY-MM-DD`). */
data class DailyChallengeSpec(
    val dateKey: String,
    val seed: Long,
    val biome: BiomeKind,
    val featuredHero: HeroId,
    val mutator: DailyMutator,
    val roomCount: Int,
    val bonusCredits: Int,
)

/** Generates identical Daily Challenge specs for all players on the same calendar day. */
object DailyChallengeGenerator {
    fun forDate(dateKey: String): DailyChallengeSpec {
        var hash = 1125899906842597L
        for (ch in dateKey) {
            hash = 31L * hash + ch.code.toLong()
        }
        val rng = DungeonSeed(hash)
        return DailyChallengeSpec(
            dateKey = dateKey,
            seed = rng.nextLong(),
            biome = rng.pick(BiomeKind.entries),
            featuredHero = rng.pick(HeroId.entries),
            mutator = rng.pick(DailyMutator.entries),
            roomCount = rng.nextInt(7, 10),
            bonusCredits = 180,
        )
    }
}

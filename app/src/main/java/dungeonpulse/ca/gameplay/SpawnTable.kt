package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.util.DungeonSeed

/** One deterministic wave of enemies for a dungeon room. */
data class EnemyWave(
    val enemies: List<EnemyKind>,
    val hpScale: Float,
)

/**
 * Pure spawn catalog mapping campaign level depth (`1..15`) and [RoomKind] to enemy waves.
 */
object SpawnTable {
    /** Generates deterministic waves for [roomKind] at [levelId] (`1..15`). */
    fun wavesForRoom(levelId: Int, roomKind: RoomKind, seed: Long): List<EnemyWave> {
        val level = levelId.coerceIn(1, 15)
        val rng = DungeonSeed(seed xor (level.toLong() * 7919L))
        val hpScale = 1f + (level - 1) * 0.08f

        return when (roomKind) {
            RoomKind.Start, RoomKind.Treasure, RoomKind.Rest -> emptyList()
            RoomKind.Combat -> listOf(
                EnemyWave(buildPoolWave(level, budget = 3 + level / 2, includeElite = false, rng = rng), hpScale),
            )
            RoomKind.Elite -> listOf(
                EnemyWave(buildPoolWave(level, budget = 4 + level / 2, includeElite = true, rng = rng), hpScale * 1.1f),
                EnemyWave(buildPoolWave(level, budget = 3 + level / 3, includeElite = true, rng = rng), hpScale * 1.1f),
            )
            RoomKind.Boss -> listOf(
                EnemyWave(
                    enemies = listOf(EnemyKind.Boss, EnemyKind.Cultist, EnemyKind.Bruiser),
                    hpScale = hpScale,
                ),
            )
        }
    }

    private fun buildPoolWave(
        level: Int,
        budget: Int,
        includeElite: Boolean,
        rng: DungeonSeed,
    ): List<EnemyKind> {
        val roster = ArrayList<EnemyKind>()
        roster += EnemyKind.Bruiser
        roster += EnemyKind.Runner
        if (level >= 2) roster += EnemyKind.Cultist
        if (level >= 4) roster += EnemyKind.Golem
        if (level >= 6 || includeElite) roster += EnemyKind.Warden

        val result = ArrayList<EnemyKind>()
        if (includeElite) {
            result += EnemyKind.Warden
        }
        val targetCount = budget.coerceIn(3, 10)
        while (result.size < targetCount) {
            result += rng.pick(roster)
        }
        return result
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.util.DungeonSeed

/** Single rolled loot entry before spawning in world space. */
data class LootDrop(
    val kind: LootKind,
    val amount: Int,
)

/** Pure deterministic drop table for defeated enemies and opened chests. */
object LootTable {
    /** Rolls deterministic drops for a defeated [kind] at [levelId] (`1..15`). */
    fun rollEnemyDrops(kind: EnemyKind, levelId: Int, rng: DungeonSeed): List<LootDrop> {
        val depthBonus = (levelId.coerceIn(1, 15) - 1) * 2
        val drops = ArrayList<LootDrop>()
        val baseCredits = when (kind) {
            EnemyKind.Bruiser -> rng.nextInt(6, 12)
            EnemyKind.Runner -> rng.nextInt(5, 10)
            EnemyKind.Cultist -> rng.nextInt(8, 14)
            EnemyKind.Golem -> rng.nextInt(16, 26)
            EnemyKind.Warden -> rng.nextInt(24, 38)
            EnemyKind.Boss -> rng.nextInt(90, 130)
        }
        drops += LootDrop(LootKind.Credits, baseCredits + depthBonus)

        val healChance = when {
            kind == EnemyKind.Boss -> 1.0f
            kind == EnemyKind.Warden || kind == EnemyKind.Golem -> 0.55f
            else -> 0.20f
        }
        if (rng.chance(healChance)) {
            drops += LootDrop(LootKind.HealthOrb, if (kind == EnemyKind.Boss) 45 else 20)
        }
        if (rng.chance(if (kind == EnemyKind.Warden || kind == EnemyKind.Boss) 0.70f else 0.25f)) {
            drops += LootDrop(LootKind.EnergyOrb, 35)
        }
        return drops
    }
}

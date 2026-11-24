package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Concrete action output returned by a boss attack pattern execution. */
data class BossPatternResult(
    val projectilesSpawned: Int = 0,
    val summonsRequested: List<EnemyKind> = emptyList(),
    val shockwaveRadius: Float = 0f,
    val shockwaveDamage: Int = 0,
)

/**
 * Attack patterns for Biome 1–3 bosses: Crypt Lord, Spore Matriarch, and Forge Colossus.
 */
object BossPatternsA {
    fun executeCryptLord(
        boss: EnemyEntity,
        hero: HeroState,
        phase: BossPhase,
        cycle: Int,
        pool: ProjectilePool,
    ): BossPatternResult {
        return if (cycle % 3 == 0) {
            val summons = if (phase == BossPhase.Phase2) {
                listOf(EnemyKind.Bruiser, EnemyKind.Runner)
            } else {
                listOf(EnemyKind.Bruiser)
            }
            BossPatternResult(summonsRequested = summons)
        } else {
            val count = if (phase == BossPhase.Phase2) 5 else 3
            val spawned = spawnAimedFan(boss, hero, pool, count = count, spreadDeg = 16f, speed = 300f)
            BossPatternResult(projectilesSpawned = spawned)
        }
    }

    fun executeSporeMatriarch(
        boss: EnemyEntity,
        hero: HeroState,
        phase: BossPhase,
        cycle: Int,
        pool: ProjectilePool,
    ): BossPatternResult {
        val count = if (phase == BossPhase.Phase2) 10 else 6
        val spawned = if (cycle % 2 == 0) {
            spawnRadialRing(boss, pool, count = count, speed = 220f)
        } else {
            spawnAimedFan(boss, hero, pool, count = 4, spreadDeg = 12f, speed = 260f)
        }
        return BossPatternResult(projectilesSpawned = spawned)
    }

    fun executeForgeColossus(
        boss: EnemyEntity,
        phase: BossPhase,
        cycle: Int,
        pool: ProjectilePool,
    ): BossPatternResult {
        return if (cycle % 2 == 0) {
            val radius = if (phase == BossPhase.Phase2) 150f else 118f
            val bolts = spawnRadialRing(boss, pool, count = if (phase == BossPhase.Phase2) 8 else 4, speed = 260f)
            BossPatternResult(
                projectilesSpawned = bolts,
                shockwaveRadius = radius,
                shockwaveDamage = boss.spec.attackDamage,
            )
        } else {
            val bolts = spawnRadialRing(boss, pool, count = 8, speed = 310f)
            BossPatternResult(projectilesSpawned = bolts)
        }
    }

    internal fun spawnAimedFan(
        boss: EnemyEntity,
        hero: HeroState,
        pool: ProjectilePool,
        count: Int,
        spreadDeg: Float,
        speed: Float,
    ): Int {
        val base = atan2((hero.y - boss.y).toDouble(), (hero.x - boss.x).toDouble())
        val step = Math.toRadians(spreadDeg.toDouble())
        val half = (count - 1) * 0.5
        for (i in 0 until count) {
            val ang = base + (i - half) * step
            pool.spawn(
                owner = ProjectileOwner.Enemy,
                x = boss.x,
                y = boss.y,
                dirX = cos(ang).toFloat(),
                dirY = sin(ang).toFloat(),
                speed = speed,
                damage = boss.spec.attackDamage,
                radius = 7f,
                lifetimeSeconds = 2.4f,
            )
        }
        return count
    }

    internal fun spawnRadialRing(
        boss: EnemyEntity,
        pool: ProjectilePool,
        count: Int,
        speed: Float,
    ): Int {
        val step = (Math.PI * 2.0) / count
        for (i in 0 until count) {
            val ang = step * i
            pool.spawn(
                owner = ProjectileOwner.Enemy,
                x = boss.x,
                y = boss.y,
                dirX = cos(ang).toFloat(),
                dirY = sin(ang).toFloat(),
                speed = speed,
                damage = boss.spec.attackDamage,
                radius = 7f,
                lifetimeSeconds = 2.6f,
            )
        }
        return count
    }
}

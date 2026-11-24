package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.math.BoundingBox

/**
 * Attack patterns for Biome 4–5 bosses: Frost Lich and Void Archon.
 */
object BossPatternsB {
    fun executeFrostLich(
        boss: EnemyEntity,
        hero: HeroState,
        phase: BossPhase,
        cycle: Int,
        pool: ProjectilePool,
    ): BossPatternResult {
        return if (cycle % 2 == 0) {
            val bolts = BossPatternsA.spawnRadialRing(boss, pool, count = if (phase == BossPhase.Phase2) 12 else 8, speed = 290f)
            BossPatternResult(projectilesSpawned = bolts)
        } else {
            val bolts = BossPatternsA.spawnAimedFan(boss, hero, pool, count = if (phase == BossPhase.Phase2) 7 else 5, spreadDeg = 11f, speed = 340f)
            BossPatternResult(projectilesSpawned = bolts)
        }
    }

    fun executeVoidArchon(
        boss: EnemyEntity,
        hero: HeroState,
        roomBounds: BoundingBox,
        phase: BossPhase,
        cycle: Int,
        pool: ProjectilePool,
    ): BossPatternResult {
        if (cycle % 2 == 0) {
            // Blink to opposite quadrant inside safe room bounds
            val inset = 84f
            val targetX = if (boss.x < roomBounds.centerX) roomBounds.right - inset else roomBounds.left + inset
            val targetY = if (boss.y < roomBounds.centerY) roomBounds.bottom - inset else roomBounds.top + inset
            boss.setPosition(targetX, targetY)
        }
        val ring = BossPatternsA.spawnRadialRing(boss, pool, count = if (phase == BossPhase.Phase2) 12 else 8, speed = 320f)
        val aimed = BossPatternsA.spawnAimedFan(boss, hero, pool, count = 3, spreadDeg = 14f, speed = 360f)
        return BossPatternResult(projectilesSpawned = ring + aimed)
    }
}

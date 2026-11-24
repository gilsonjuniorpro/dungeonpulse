package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.math.BoundingBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BossPatternsBTest {
    @Test
    fun voidArchonBlinksInsideBoundsAndFrostLichFiresShards() {
        val bounds = BoundingBox(0f, 0f, 720f, 432f)
        val boss = EnemyEntity().apply { init(100, EnemyKind.Boss, 120f, 120f) }
        val hero = HeroState.create(HeroId.Arcane, 360f, 216f)
        val pool = ProjectilePool(64)

        val frost = BossPatternsB.executeFrostLich(boss, hero, BossPhase.Phase2, cycle = 1, pool = pool)
        assertEquals(7, frost.projectilesSpawned)

        val archon = BossPatternsB.executeVoidArchon(boss, hero, bounds, BossPhase.Phase2, cycle = 2, pool = pool)
        assertEquals(15, archon.projectilesSpawned)
        assertTrue("Archon must teleport across room center", boss.x > bounds.centerX)
        assertTrue(bounds.contains(boss.x, boss.y))
    }
}

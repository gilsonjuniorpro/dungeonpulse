package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BossPatternsATest {
    @Test
    fun phaseTwoEscalatesCryptLordSporeMatriarchAndForgeColossus() {
        val boss = EnemyEntity().apply { init(99, EnemyKind.Boss, 300f, 200f) }
        val hero = HeroState.create(HeroId.Vanguard, 100f, 200f)
        val pool = ProjectilePool(32)

        val cryptP1 = BossPatternsA.executeCryptLord(boss, hero, BossPhase.Phase1, cycle = 1, pool = pool)
        val cryptP2 = BossPatternsA.executeCryptLord(boss, hero, BossPhase.Phase2, cycle = 1, pool = pool)
        assertTrue(cryptP2.projectilesSpawned > cryptP1.projectilesSpawned)

        val summon = BossPatternsA.executeCryptLord(boss, hero, BossPhase.Phase2, cycle = 3, pool = pool)
        assertEquals(2, summon.summonsRequested.size)

        val spore = BossPatternsA.executeSporeMatriarch(boss, hero, BossPhase.Phase2, cycle = 2, pool = pool)
        assertEquals(10, spore.projectilesSpawned)

        val forge = BossPatternsA.executeForgeColossus(boss, BossPhase.Phase2, cycle = 2, pool = pool)
        assertTrue(forge.shockwaveRadius >= 150f)
    }
}

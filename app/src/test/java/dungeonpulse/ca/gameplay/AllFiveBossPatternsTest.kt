package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.math.BoundingBox
import org.junit.Assert.assertTrue
import org.junit.Test

class AllFiveBossPatternsTest {
    @Test
    fun allFiveBossesEmitEscalatedPhase2Patterns() {
        val hero = HeroState.create(HeroId.Vanguard, 320f, 240f)
        val pool = ProjectilePool(128)
        val boss = EnemyEntity().apply { init(1, EnemyKind.Boss, 180f, 180f, 1f) }
        val room = BoundingBox(48f, 48f, 520f, 360f)

        val crypt1 = BossPatternsA.executeCryptLord(boss, hero, BossPhase.Phase1, 1, pool)
        val crypt2 = BossPatternsA.executeCryptLord(boss, hero, BossPhase.Phase2, 1, pool)
        assertTrue(crypt2.projectilesSpawned > crypt1.projectilesSpawned)

        val spore2 = BossPatternsA.executeSporeMatriarch(boss, hero, BossPhase.Phase2, 2, pool)
        assertTrue(spore2.projectilesSpawned >= 10)

        val forge2 = BossPatternsA.executeForgeColossus(boss, BossPhase.Phase2, 2, pool)
        assertTrue(forge2.shockwaveRadius >= 140f)

        val frost2 = BossPatternsB.executeFrostLich(boss, hero, BossPhase.Phase2, 2, pool)
        assertTrue(frost2.projectilesSpawned >= 12)

        val beforeX = boss.x
        val void2 = BossPatternsB.executeVoidArchon(boss, hero, room, BossPhase.Phase2, 2, pool)
        assertTrue(void2.projectilesSpawned >= 15)
        assertTrue(boss.x != beforeX)
    }
}

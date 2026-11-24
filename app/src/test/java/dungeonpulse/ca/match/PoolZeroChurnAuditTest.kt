package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertTrue
import org.junit.Test

class PoolZeroChurnAuditTest {
    @Test
    fun thousandTicksOfCombatKeepAllPoolsBounded() {
        val session = PlayableVaultSession(DungeonLaunchConfig(levelId = 3, heroId = "arcane", seed = 9090L))
        session.buildStage(Overlay())
        val initialProjCreated = session.projectiles.createdCount
        val initialEnemiesCreated = session.enemies.createdCount
        val initialLootCreated = session.lootPool.createdCount

        session.onAttackDown()
        repeat(1000) { tick ->
            if (tick % 120 == 0) session.onDashPress()
            if (tick % 240 == 0) session.onSpecialPress()
            session.step(1f / 60f)
        }
        session.onAttackUp()

        assertTrue("Projectile pool grew unexpectedly", session.projectiles.createdCount <= initialProjCreated)
        assertTrue("Enemy pool grew unexpectedly", session.enemies.createdCount <= initialEnemiesCreated)
        assertTrue("Loot pool grew unexpectedly", session.lootPool.createdCount <= initialLootCreated)
    }
}

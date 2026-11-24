package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import org.junit.Assert.assertEquals
import org.junit.Test

class EnemyPoolTest {
    @Test
    fun recyclesDeadWavesWithoutExtraAllocationsOrResidualState() {
        val pool = EnemyPool(initialCapacity = 12)
        assertEquals(12, pool.createdCount)

        repeat(40) {
            repeat(5) { idx ->
                val e = pool.spawn(EnemyKind.Warden, idx * 48f, 96f)
                e.attackCooldown = 1.5f
                e.takeDamage(999)
            }
            assertEquals(5, pool.pruneDead())
        }

        assertEquals(0, pool.activeEnemies.size)
        assertEquals(12, pool.createdCount)
        assertEquals(12, pool.idleCount)

        val fresh = pool.spawn(EnemyKind.Runner, 48f, 48f)
        assertEquals(0f, fresh.attackCooldown, 0.001f)
        assertEquals(0f, fresh.hitFlashRemaining, 0.001f)
        assertEquals(EnemyCatalog.spec(EnemyKind.Runner).maxHp, fresh.hp)
    }
}

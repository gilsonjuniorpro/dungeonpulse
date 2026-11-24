package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShadowCombatTest {
    @Test
    fun firesSymmetricTwinDaggersIntoPool() {
        val hero = HeroState.create(HeroId.Shadow, 100f, 100f).apply { setAim(1f, 0f) }
        val pool = ProjectilePool(8)
        val combat = ShadowCombat()

        val shots = combat.tryAttack(hero, pool)
        assertEquals(2, shots.size)
        assertEquals(2, pool.activeProjectiles.size)
        assertTrue(shots[0].vy < 0f && shots[1].vy > 0f)
        assertEquals(shots[0].vx, shots[1].vx, 0.01f)
        assertTrue(combat.tryAttack(hero, pool).isEmpty())
    }
}

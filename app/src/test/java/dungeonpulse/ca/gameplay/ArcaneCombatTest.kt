package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcaneCombatTest {
    @Test
    fun runeBoltPiercesAndSteersTowardOffsetTarget() {
        val hero = HeroState.create(HeroId.Arcane, 0f, 0f).apply { setAim(1f, 0f) }
        val pool = ProjectilePool(4)
        val combat = ArcaneCombat()

        val bolt = combat.tryAttack(hero, pool)
        assertNotNull(bolt)
        assertEquals(2, bolt!!.remainingPierces)
        assertEquals(0f, bolt.vy, 0.001f)

        ArcaneCombat.steerHoming(bolt, targetX = 120f, targetY = 80f, deltaSeconds = 0.1f)
        assertTrue("Bolt should curve downward toward +Y target", bolt.vy > 10f)
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroVitalsTest {
    @Test
    fun shieldAbsorbsBeforeHpAndIFramesBlockImmediateFollowup() {
        val vitals = HeroVitals.fromSpec(HeroCatalog.spec(HeroId.Vanguard))
        val firstHit = vitals.takeDamage(55)
        assertEquals(55, firstHit)
        assertEquals(0, vitals.shield)
        assertEquals(115, vitals.hp)
        assertTrue(vitals.isInvulnerable)

        assertEquals(0, vitals.takeDamage(30))
        vitals.update(0.6f)
        assertFalse(vitals.isInvulnerable)
        assertEquals(20, vitals.takeDamage(20))
        assertEquals(95, vitals.hp)
        assertEquals(75, vitals.totalDamageTaken)
    }

    @Test
    fun energySpendAndRegenClampCorrectly() {
        val vitals = HeroVitals.fromSpec(HeroCatalog.spec(HeroId.Shadow))
        assertTrue(vitals.spendEnergy(60f))
        assertFalse(vitals.spendEnergy(60f))
        vitals.update(2.0f)
        assertTrue(vitals.energy > 90f)
    }
}

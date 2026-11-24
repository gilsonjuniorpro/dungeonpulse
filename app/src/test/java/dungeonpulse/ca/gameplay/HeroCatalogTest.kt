package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroCatalogTest {
    @Test
    fun archetypesHaveDistinctTacticalStrengths() {
        val vanguard = HeroCatalog.spec(HeroId.Vanguard)
        val shadow = HeroCatalog.spec(HeroId.Shadow)
        val arcane = HeroCatalog.spec(HeroId.Arcane)

        assertTrue(vanguard.maxHp > shadow.maxHp && vanguard.maxHp > arcane.maxHp)
        assertTrue(shadow.moveSpeed > vanguard.moveSpeed && shadow.moveSpeed > arcane.moveSpeed)
        assertTrue(arcane.maxEnergy > vanguard.maxEnergy && arcane.maxShield > shadow.maxShield)
        assertEquals(HeroId.Vanguard, HeroId.fromWireId("unknown"))
        assertEquals(HeroId.Arcane, HeroId.fromWireId("ARCANE"))
    }
}

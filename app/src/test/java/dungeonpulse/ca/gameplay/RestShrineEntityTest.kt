package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestShrineEntityTest {
    @Test
    fun shrineRestoresHpAndShieldOnceOnly() {
        val hero = HeroState.create(HeroId.Vanguard, 200f, 200f)
        hero.vitals.takeDamage(90, grantIFrames = false)
        val shrine = RestShrineEntity(210f, 200f)

        val restored = shrine.activate(hero)
        assertTrue(restored > 50)
        assertEquals(hero.vitals.maxShield, hero.vitals.shield)
        assertEquals(0, shrine.activate(hero))
    }
}

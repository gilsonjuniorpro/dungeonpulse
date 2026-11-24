package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertTrue
import org.junit.Test

class VanguardSpecialTest {
    @Test
    fun aegisSlamRestoresDepletedShieldAndCreatesFullCircleShockwave() {
        val hero = HeroState.create(HeroId.Vanguard, 300f, 300f)
        hero.vitals.takeDamage(35, grantIFrames = false)
        val result = VanguardSpecial.cast(hero)

        assertTrue(result.shieldRestored > 0)
        assertTrue(result.shockwave.overlapsCircle(200f, 300f, 12f))
        assertTrue(result.shockwave.overlapsCircle(300f, 410f, 12f))
        assertTrue(hero.vitals.isInvulnerable)
    }
}

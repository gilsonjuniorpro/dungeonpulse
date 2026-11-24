package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShrineAndSecretAlcovesTest {
    @Test
    fun shrineRestoresOnceAndSecretWallCountsUniqueDiscoveries() {
        val hero = HeroState.create(HeroId.Vanguard, 100f, 100f)
        hero.vitals.takeDamage(70)
        val shrine = RestShrineEntity(100f, 100f)
        assertTrue(shrine.isInReach(hero.x, hero.y))
        assertTrue(shrine.activate(hero) > 0)
        assertEquals(0, shrine.activate(hero))

        val secrets = SecretWallTracker(listOf(SecretWallSpot(1, 200f, 200f), SecretWallSpot(2, 400f, 400f)))
        assertTrue(secrets.probeStrike(205f, 200f, 20f) != null)
        assertTrue(secrets.probeStrike(205f, 200f, 20f) == null)
        assertEquals(1, secrets.discoveredCount)
    }
}

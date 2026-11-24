package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcaneSpecialTest {
    @Test
    fun runeNovaSpawnsEightRadialBoltsAndCyanAuraLight() {
        val hero = HeroState.create(HeroId.Arcane, 240f, 180f)
        val pool = ProjectilePool(16)
        val result = ArcaneSpecial.cast(hero, pool)

        assertEquals(8, result.projectiles.size)
        assertEquals(8, pool.activeProjectiles.size)
        assertEquals(240f, result.auraLight.x, 0.001f)
        assertTrue(result.auraLight.intensityAt(240f, 180f) > 0.5f)
    }
}

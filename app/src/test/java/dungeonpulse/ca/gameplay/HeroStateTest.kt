package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Test

class HeroStateTest {
    @Test
    fun positionSyncsToNodeAndAimNormalizesDiagonalVector() {
        val hero = HeroState.create(HeroId.Arcane, startX = 120f, startY = 240f)
        assertEquals(120f, hero.node.x, 0.001f)
        assertEquals(240f, hero.node.y, 0.001f)

        hero.setAim(0f, 5f)
        assertEquals(0f, hero.aimX, 0.001f)
        assertEquals(1f, hero.aimY, 0.001f)
        assertEquals(90f, hero.facingDegrees, 0.1f)

        // Zero vector preserves previous aim.
        hero.setAim(0f, 0f)
        assertEquals(90f, hero.facingDegrees, 0.1f)
    }
}

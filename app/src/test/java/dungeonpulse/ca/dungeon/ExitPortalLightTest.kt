package dungeonpulse.ca.dungeon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExitPortalLightTest {
    @Test
    fun unlockingPortalBoostsRadiusAndIntensity() {
        val portal = ExitPortalLight(worldX = 240f, worldY = 240f)
        assertFalse(portal.isUnlocked)
        val sealedIntensity = portal.light.intensityAt(240f, 240f)

        portal.setUnlocked(true)
        portal.update(0.2f)
        assertTrue(portal.isUnlocked)
        val activeIntensity = portal.light.intensityAt(240f, 240f)
        assertTrue("Unlocked portal should glow brighter", activeIntensity > sealedIntensity * 3f)
    }
}

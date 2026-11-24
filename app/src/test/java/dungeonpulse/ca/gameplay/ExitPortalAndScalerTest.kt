package dungeonpulse.ca.gameplay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExitPortalAndScalerTest {
    @Test
    fun portalRequiresUnlockAndScalerIncreasesMonotonically() {
        val portal = ExitPortalEntity(240f, 180f)
        assertFalse(portal.isEnteredBy(240f, 180f))
        portal.unlock()
        assertTrue(portal.isEnteredBy(250f, 185f))

        for (lvl in 1..14) {
            val a = LevelDifficultyScaler.forLevel(lvl)
            val b = LevelDifficultyScaler.forLevel(lvl + 1)
            assertTrue(b.hpMultiplier > a.hpMultiplier)
            assertTrue(b.damageMultiplier > a.damageMultiplier)
            assertTrue(b.speedMultiplier > a.speedMultiplier)
        }
    }
}

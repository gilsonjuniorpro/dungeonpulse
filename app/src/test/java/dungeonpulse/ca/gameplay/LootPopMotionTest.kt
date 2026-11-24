package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LootPopMotionTest {
    @Test
    fun liftsMidArcAndLandsAtTargetPosition() {
        val pop = LootPopMotion(100f, 100f, 150f, 100f, arcHeight = 28f, durationSeconds = 0.4f)
        pop.update(0.2f)
        assertTrue("Loot should rise above baseline at midpoint", pop.currentY < 80f)
        pop.update(0.25f)
        assertTrue(pop.isFinished)
        assertEquals(150f, pop.currentX, 0.1f)
        assertEquals(100f, pop.currentY, 0.1f)
    }
}

package dungeonpulse.ca.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunResultTest {
    @Test
    fun flawlessAndFullClearFlagsReflectRunMetrics() {
        val perfect = RunResult(1, HeroId.Shadow, true, 75f, 7, 7, 22, 0, 9, 1, 4500L, 180, 3)
        assertTrue(perfect.isFlawless)
        assertTrue(perfect.isFullClear)

        val bruised = perfect.copy(damageTaken = 12, clearedRooms = 5)
        assertFalse(bruised.isFlawless)
        assertFalse(bruised.isFullClear)
    }
}

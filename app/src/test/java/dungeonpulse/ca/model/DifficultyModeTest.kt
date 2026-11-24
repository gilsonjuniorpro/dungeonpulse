package dungeonpulse.ca.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DifficultyModeTest {
    @Test
    fun hardAndInsaneUnlockOnlyAfterLevelFifteenClear() {
        assertTrue(DifficultyMode.Normal.isUnlocked(level15Cleared = false))
        assertFalse(DifficultyMode.Hard.isUnlocked(level15Cleared = false))
        assertFalse(DifficultyMode.Insane.isUnlocked(level15Cleared = false))

        assertTrue(DifficultyMode.Hard.isUnlocked(level15Cleared = true))
        assertTrue(DifficultyMode.Insane.isUnlocked(level15Cleared = true))
        assertTrue(DifficultyMode.Insane.creditMultiplier > DifficultyMode.Hard.creditMultiplier)
    }
}

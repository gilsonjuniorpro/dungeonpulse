package dungeonpulse.ca.match

import org.junit.Assert.assertEquals
import org.junit.Test

class PulseDungeonLaunchConfigTest {
    @Test
    fun normalizedClampsLevelBoundsAndHeroName() {
        val low = DungeonLaunchConfig(levelId = -3, heroId = "  ").normalized()
        assertEquals(1, low.levelId)
        assertEquals("vanguard", low.heroId)

        val high = DungeonLaunchConfig(levelId = 99, heroId = "Arcane").normalized()
        assertEquals(15, high.levelId)
        assertEquals("arcane", high.heroId)
    }
}

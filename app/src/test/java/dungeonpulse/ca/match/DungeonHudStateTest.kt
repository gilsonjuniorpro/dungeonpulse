package dungeonpulse.ca.match

import org.junit.Assert.assertEquals
import org.junit.Test

class DungeonHudStateTest {
    @Test
    fun victoryStarsRewardLowDamageAndFullExploration() {
        val flawless = DungeonHudState(
            hp = 100,
            maxHp = 100,
            clearedRooms = 7,
            totalRooms = 7,
            damageTaken = 20,
            phase = DungeonRunPhase.Victory,
        )
        assertEquals(3, flawless.victoryStars())

        val bruised = flawless.copy(damageTaken = 90, clearedRooms = 4)
        assertEquals(1, bruised.victoryStars())

        val defeat = flawless.copy(phase = DungeonRunPhase.Defeat)
        assertEquals(0, defeat.victoryStars())
    }
}

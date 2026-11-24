package dungeonpulse.ca.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomKindTest {
    @Test
    fun hostileRoomsLockDoorsUntilCleared() {
        assertTrue(RoomKind.Combat.isHostile)
        assertTrue(RoomKind.Elite.isHostile)
        assertTrue(RoomKind.Boss.isHostile)
        assertFalse(RoomKind.Start.isHostile)
        assertFalse(RoomKind.Treasure.isHostile)
        assertFalse(RoomKind.Rest.isHostile)
    }

    @Test
    fun rewardProgressionIncreasesFromCombatToBoss() {
        assertTrue(RoomKind.Boss.clearScoreBonus > RoomKind.Elite.clearScoreBonus)
        assertTrue(RoomKind.Elite.clearScoreBonus > RoomKind.Combat.clearScoreBonus)
        assertTrue(RoomKind.Rest.hasRestShrine)
        assertTrue(RoomKind.Treasure.hasGuaranteedChest)
    }
}

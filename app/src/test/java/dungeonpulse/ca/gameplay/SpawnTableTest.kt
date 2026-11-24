package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpawnTableTest {
    @Test
    fun nonHostileRoomsSpawnNothingWhileHostileRoomsScaleWithDepth() {
        assertTrue(SpawnTable.wavesForRoom(1, RoomKind.Start, 10L).isEmpty())
        assertTrue(SpawnTable.wavesForRoom(5, RoomKind.Rest, 10L).isEmpty())

        val early = SpawnTable.wavesForRoom(1, RoomKind.Combat, 42L)
        val late = SpawnTable.wavesForRoom(15, RoomKind.Combat, 42L)
        assertEquals(1, early.size)
        assertTrue(late.first().enemies.size > early.first().enemies.size)
        assertTrue(late.first().hpScale > early.first().hpScale)

        val elite = SpawnTable.wavesForRoom(7, RoomKind.Elite, 99L)
        assertEquals(2, elite.size)
        assertTrue(EnemyKind.Warden in elite.first().enemies)

        val boss = SpawnTable.wavesForRoom(3, RoomKind.Boss, 77L)
        assertTrue(EnemyKind.Boss in boss.first().enemies)
    }

    @Test
    fun spawnTableIsDeterministicForIdenticalSeed() {
        val a = SpawnTable.wavesForRoom(8, RoomKind.Elite, 555L)
        val b = SpawnTable.wavesForRoom(8, RoomKind.Elite, 555L)
        assertEquals(a, b)
    }
}

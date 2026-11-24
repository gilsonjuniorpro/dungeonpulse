package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomEncounterControllerTest {
    @Test
    fun eliteMultiWaveSpawnsSecondWaveBeforeUnlockingRoom() {
        val spawned = mutableListOf<Int>()
        val clearedRooms = mutableListOf<Int>()
        val ctrl = RoomEncounterController(
            onSpawnWave = { idx, _ -> spawned += idx },
            onRoomCleared = { id, _ -> clearedRooms += id },
        )

        val waves = listOf(
            EnemyWave(listOf(EnemyKind.Bruiser, EnemyKind.Runner), 1.0f),
            EnemyWave(listOf(EnemyKind.Warden, EnemyKind.Cultist), 1.1f),
        )
        ctrl.begin(roomId = 4, roomKind = RoomKind.Elite, scheduledWaves = waves)
        assertTrue(ctrl.isLocked)
        assertEquals(listOf(0), spawned)

        ctrl.update(aliveEnemiesCount = 2)
        assertTrue(ctrl.isLocked)

        // Wave 0 cleared -> wave 1 spawns, room stays locked
        ctrl.update(aliveEnemiesCount = 0)
        assertTrue(ctrl.isLocked)
        assertEquals(listOf(0, 1), spawned)
        assertEquals(2, ctrl.currentWaveNumber)

        // Wave 1 cleared -> room unlocks once
        ctrl.update(aliveEnemiesCount = 0)
        ctrl.update(aliveEnemiesCount = 0)
        assertFalse(ctrl.isLocked)
        assertEquals(listOf(4), clearedRooms)
    }

    @Test
    fun nonHostileEmptyWaveClearsImmediately() {
        var cleared = false
        val ctrl = RoomEncounterController(onRoomCleared = { _, _ -> cleared = true })
        ctrl.begin(1, RoomKind.Treasure, emptyList())
        assertTrue(cleared)
        assertFalse(ctrl.isLocked)
    }
}

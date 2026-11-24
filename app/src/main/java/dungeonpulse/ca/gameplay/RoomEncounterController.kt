package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.RoomKind

/**
 * Coordinates multi-wave combat encounters within a single dungeon room.
 */
class RoomEncounterController(
    private val onSpawnWave: (waveIndex: Int, wave: EnemyWave) -> Unit = { _, _ -> },
    private val onRoomCleared: (roomId: Int, roomKind: RoomKind) -> Unit = { _, _ -> },
) {
    private var activeRoomId: Int = -1
    private var activeRoomKind: RoomKind = RoomKind.Start
    private var waves: List<EnemyWave> = emptyList()
    private var currentWaveIndex: Int = -1
    private var cleared: Boolean = true

    /** True while doors must remain sealed for active combat. */
    val isLocked: Boolean get() = !cleared

    /** 1-based current wave number (0 when idle). */
    val currentWaveNumber: Int get() = if (currentWaveIndex >= 0) currentWaveIndex + 1 else 0

    /** Total waves scheduled for the active room. */
    val totalWaves: Int get() = waves.size

    /** Starts an encounter for [roomId] with [scheduledWaves]. Empty waves clear immediately. */
    fun begin(roomId: Int, roomKind: RoomKind, scheduledWaves: List<EnemyWave>) {
        activeRoomId = roomId
        activeRoomKind = roomKind
        waves = scheduledWaves
        if (scheduledWaves.isEmpty()) {
            currentWaveIndex = -1
            cleared = true
            onRoomCleared(roomId, roomKind)
            return
        }
        cleared = false
        currentWaveIndex = 0
        onSpawnWave(0, scheduledWaves[0])
    }

    /**
     * Evaluates encounter progress given [aliveEnemiesCount].
     * Advances to the next wave or emits room clear once the final wave falls.
     */
    fun update(aliveEnemiesCount: Int) {
        if (cleared || aliveEnemiesCount > 0) return
        val nextIndex = currentWaveIndex + 1
        if (nextIndex < waves.size) {
            currentWaveIndex = nextIndex
            onSpawnWave(nextIndex, waves[nextIndex])
        } else {
            cleared = true
            onRoomCleared(activeRoomId, activeRoomKind)
        }
    }
}

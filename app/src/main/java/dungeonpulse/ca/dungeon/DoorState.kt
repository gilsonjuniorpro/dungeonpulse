package dungeonpulse.ca.dungeon

/** Current passability state of a doorway edge between two rooms. */
enum class DoorState {
    Open,
    LockedCombat,
    LockedKey,
}

/**
 * Tracks live [DoorState] for every undirected doorway in a [RoomGraph].
 */
class DoorController(
    private val graph: RoomGraph,
) {
    private val states = LinkedHashMap<Pair<Int, Int>, DoorState>()

    init {
        for (edge in graph.edges) {
            val key = edgeKey(edge.fromId, edge.toId)
            if (key !in states) {
                states[key] = if (edge.requiresKey) DoorState.LockedKey else DoorState.Open
            }
        }
    }

    /** Returns the current [DoorState] for the doorway between [roomA] and [roomB]. */
    fun state(roomA: Int, roomB: Int): DoorState =
        states[edgeKey(roomA, roomB)] ?: DoorState.Open

    /** Returns true when actors may pass through the doorway between [roomA] and [roomB]. */
    fun isOpen(roomA: Int, roomB: Int): Boolean = state(roomA, roomB) == DoorState.Open

    /** Seals all currently open exits of [roomId] when a hostile encounter starts. */
    fun sealForCombat(roomId: Int) {
        for (edge in graph.edgesFrom(roomId)) {
            val key = edgeKey(edge.fromId, edge.toId)
            if (states[key] == DoorState.Open) {
                states[key] = DoorState.LockedCombat
            }
        }
    }

    /** Re-opens all combat-sealed exits of [roomId] on room clear; key-locked doors stay locked. */
    fun releaseCombatSeal(roomId: Int) {
        for (edge in graph.edgesFrom(roomId)) {
            val key = edgeKey(edge.fromId, edge.toId)
            if (states[key] == DoorState.LockedCombat) {
                states[key] = DoorState.Open
            }
        }
    }

    /** Attempts to unlock a [DoorState.LockedKey] doorway. Returns true if it transitioned to [DoorState.Open]. */
    fun unlockWithKey(roomA: Int, roomB: Int): Boolean {
        val key = edgeKey(roomA, roomB)
        if (states[key] != DoorState.LockedKey) return false
        states[key] = DoorState.Open
        return true
    }

    private fun edgeKey(a: Int, b: Int): Pair<Int, Int> = minOf(a, b) to maxOf(a, b)
}

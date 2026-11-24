package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.GridCell

/** Fog-of-war visibility state for a room on the floor minimap. */
enum class RoomVisibility {
    Unseen,
    Scouted,
    Explored,
    Active,
}

/**
 * Tracks discovered rooms and provides [BooleanGrid] flood-fill exploration from any hero tile.
 */
class RoomVisibilityMap(
    private val graph: RoomGraph,
) {
    private val states = LinkedHashMap<Int, RoomVisibility>(graph.rooms.size)
    private var currentActiveRoomId: Int? = null

    init {
        for (room in graph.rooms) {
            states[room.id] = RoomVisibility.Unseen
        }
        graph.startRoom?.let { visitRoom(it.id) }
    }

    /** Returns the [RoomVisibility] of [roomId]. */
    fun visibility(roomId: Int): RoomVisibility = states[roomId] ?: RoomVisibility.Unseen

    /** Marks [roomId] as [RoomVisibility.Active], demotes previous active room to [RoomVisibility.Explored], and scouts neighbors. */
    fun visitRoom(roomId: Int) {
        currentActiveRoomId?.let { prev ->
            if (prev != roomId && states[prev] == RoomVisibility.Active) {
                states[prev] = RoomVisibility.Explored
            }
        }
        states[roomId] = RoomVisibility.Active
        currentActiveRoomId = roomId
        for (neighbor in graph.neighbors(roomId)) {
            if (states[neighbor.id] == RoomVisibility.Unseen) {
                states[neighbor.id] = RoomVisibility.Scouted
            }
        }
    }

    /** Count of rooms visited ([RoomVisibility.Explored] or [RoomVisibility.Active]). */
    fun exploredCount(): Int =
        states.values.count { it == RoomVisibility.Explored || it == RoomVisibility.Active }

    companion object {
        /**
         * Flood-fills walkable tiles reachable from [origin] on [grid] up to [maxSteps] Manhattan steps.
         */
        fun floodFill(
            grid: BooleanGrid,
            origin: GridCell,
            maxSteps: Int = Int.MAX_VALUE,
        ): Set<GridCell> {
            if (!grid.isWalkable(origin)) return emptySet()
            val revealed = LinkedHashSet<GridCell>()
            val queue = ArrayDeque<Pair<GridCell, Int>>()
            revealed += origin
            queue.addLast(origin to 0)
            while (queue.isNotEmpty()) {
                val (cell, dist) = queue.removeFirst()
                if (dist >= maxSteps) continue
                val neighbors = arrayOf(
                    GridCell(cell.column + 1, cell.row),
                    GridCell(cell.column - 1, cell.row),
                    GridCell(cell.column, cell.row + 1),
                    GridCell(cell.column, cell.row - 1),
                )
                for (next in neighbors) {
                    if (grid.isWalkable(next) && revealed.add(next)) {
                        queue.addLast(next to (dist + 1))
                    }
                }
            }
            return revealed
        }
    }
}

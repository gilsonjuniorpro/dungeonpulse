package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.util.DungeonSeed

/**
 * Deterministically builds a connected multi-room [RoomGraph] for a campaign level or daily floor.
 */
object DungeonFloorBuilder {
    /**
     * Generates a floor containing [roomCount] rooms (clamped to `5..12`), always starting with
     * [RoomKind.Start], ending at the farthest node with [RoomKind.Boss], and placing a vault key
     * on an unlocked branch before the boss doorway.
     */
    fun build(
        seed: Long,
        roomCount: Int = 7,
        roomColumns: Int = 15,
        roomRows: Int = 9,
        lockBossDoor: Boolean = true,
    ): RoomGraph {
        val count = roomCount.coerceIn(5, 12)
        val rng = DungeonSeed(seed)
        val coords = ArrayList<Pair<Int, Int>>(count)
        val occupied = LinkedHashSet<Pair<Int, Int>>()
        val rawEdges = ArrayList<Pair<Int, Int>>()

        coords += 0 to 0
        occupied += 0 to 0

        val dirs = CardinalDirection.entries
        var guard = 0
        while (coords.size < count && guard < 500) {
            guard++
            val parentIdx = rng.nextInt(coords.size)
            val (px, py) = coords[parentIdx]
            val dir = dirs[rng.nextInt(dirs.size)]
            val candidate = (px + dir.dx) to (py + dir.dy)
            if (candidate in occupied) continue
            val newIdx = coords.size
            coords += candidate
            occupied += candidate
            rawEdges += parentIdx to newIdx
        }

        // Choose the room farthest from (0, 0) in Manhattan distance as Boss room.
        val bossIdx = (1 until coords.size).maxBy { idx ->
            kotlin.math.abs(coords[idx].first) + kotlin.math.abs(coords[idx].second)
        }

        // Assign room kinds cleanly across remaining slots.
        val nonTerminal = (1 until coords.size).filter { it != bossIdx }
        val treasureIdx = nonTerminal.first()
        val restIdx = if (nonTerminal.size >= 3) nonTerminal[1] else -1
        val eliteIdx = if (nonTerminal.size >= 4) nonTerminal.last() else -1
        val keyRoomIdx = treasureIdx

        val nodes = coords.indices.map { idx ->
            val kind = when (idx) {
                0 -> RoomKind.Start
                bossIdx -> RoomKind.Boss
                treasureIdx -> RoomKind.Treasure
                restIdx -> RoomKind.Rest
                eliteIdx -> RoomKind.Elite
                else -> RoomKind.Combat
            }
            val pillars = kind == RoomKind.Combat || kind == RoomKind.Elite || kind == RoomKind.Boss
            RoomNode(
                id = idx,
                gridX = coords[idx].first,
                gridY = coords[idx].second,
                kind = kind,
                blueprint = RoomBlueprint.walledRoom(roomColumns, roomRows, pillars = pillars),
                grantsVaultKey = idx == keyRoomIdx,
            )
        }

        val edges = ArrayList<RoomEdge>(rawEdges.size * 2)
        for ((a, b) in rawEdges) {
            val (ax, ay) = coords[a]
            val (bx, by) = coords[b]
            val dir = CardinalDirection.entries.first { it.dx == bx - ax && it.dy == by - ay }
            val locked = lockBossDoor && (a == bossIdx || b == bossIdx)
            edges += RoomEdge(a, b, dir, requiresKey = locked)
            edges += RoomEdge(b, a, dir.opposite(), requiresKey = locked)
        }

        return RoomGraph(nodes, edges)
    }
}

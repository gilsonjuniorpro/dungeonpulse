package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind

/** Cardinal direction connecting two adjacent rooms on a dungeon floor. */
enum class CardinalDirection(val dx: Int, val dy: Int) {
    North(0, -1),
    East(1, 0),
    South(0, 1),
    West(-1, 0);

    /** Returns the opposite doorway direction on the neighboring room. */
    fun opposite(): CardinalDirection = when (this) {
        North -> South
        East -> West
        South -> North
        West -> East
    }
}

/** One room vertex inside a [RoomGraph]. */
data class RoomNode(
    val id: Int,
    val gridX: Int,
    val gridY: Int,
    val kind: RoomKind,
    val blueprint: RoomBlueprint,
    val grantsVaultKey: Boolean = false,
)

/** Directed doorway link from [fromId] to [toId] along [direction]. */
data class RoomEdge(
    val fromId: Int,
    val toId: Int,
    val direction: CardinalDirection,
    val requiresKey: Boolean = false,
)

/**
 * Connected floor topology of rooms and doorways.
 */
class RoomGraph(
    val rooms: List<RoomNode>,
    val edges: List<RoomEdge>,
) {
    private val byId: Map<Int, RoomNode> = rooms.associateBy { it.id }
    private val byCoord: Map<Pair<Int, Int>, RoomNode> = rooms.associateBy { it.gridX to it.gridY }
    private val outgoing: Map<Int, List<RoomEdge>> = edges.groupBy { it.fromId }

    /** Start room of the floor, or null if absent. */
    val startRoom: RoomNode? get() = rooms.firstOrNull { it.kind == RoomKind.Start }

    /** Boss room of the floor, or null if absent. */
    val bossRoom: RoomNode? get() = rooms.firstOrNull { it.kind == RoomKind.Boss }

    /** Looks up a room by [id]. */
    fun room(id: Int): RoomNode? = byId[id]

    /** Looks up a room by floor grid coordinate. */
    fun roomAt(gridX: Int, gridY: Int): RoomNode? = byCoord[gridX to gridY]

    /** Returns all outgoing doorway edges from [roomId]. */
    fun edgesFrom(roomId: Int): List<RoomEdge> = outgoing[roomId].orEmpty()

    /** Returns the outgoing edge in [direction] from [roomId], if any. */
    fun edge(roomId: Int, direction: CardinalDirection): RoomEdge? =
        edgesFrom(roomId).firstOrNull { it.direction == direction }

    /** Returns adjacent neighbor rooms reachable directly from [roomId]. */
    fun neighbors(roomId: Int): List<RoomNode> =
        edgesFrom(roomId).mapNotNull { byId[it.toId] }
}

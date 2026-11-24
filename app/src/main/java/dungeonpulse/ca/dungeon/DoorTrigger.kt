package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.math.BoundingBox

/** World-space trigger rectangle placed on one doorway edge of a room. */
data class DoorTriggerZone(
    val fromRoomId: Int,
    val toRoomId: Int,
    val direction: CardinalDirection,
    val bounds: BoundingBox,
)

/** Outcome when the hero touches a [DoorTriggerZone]. */
sealed interface DoorTriggerOutcome {
    data class Crossed(val targetRoomId: Int, val direction: CardinalDirection) : DoorTriggerOutcome
    data class BlockedByKey(val targetRoomId: Int) : DoorTriggerOutcome
    data object BlockedByCombat : DoorTriggerOutcome
    data object None : DoorTriggerOutcome
}

/**
 * Generates and evaluates doorway trigger boxes for a [StitchedFloor].
 */
class DoorTriggerSystem(
    private val graph: RoomGraph,
    private val floor: StitchedFloor,
    private val doors: DoorController,
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
) {
    /** All doorway triggers indexed by originating room ID. */
    val zonesByRoom: Map<Int, List<DoorTriggerZone>> = buildZones()

    /** Evaluates whether a hero at ([heroX], [heroY]) inside [activeRoomId] triggers a doorway. */
    fun evaluate(activeRoomId: Int, heroX: Float, heroY: Float): DoorTriggerOutcome {
        val zones = zonesByRoom[activeRoomId].orEmpty()
        for (zone in zones) {
            if (!zone.bounds.contains(heroX, heroY)) continue
            return when (doors.state(zone.fromRoomId, zone.toRoomId)) {
                DoorState.Open -> DoorTriggerOutcome.Crossed(zone.toRoomId, zone.direction)
                DoorState.LockedKey -> DoorTriggerOutcome.BlockedByKey(zone.toRoomId)
                DoorState.LockedCombat -> DoorTriggerOutcome.BlockedByCombat
            }
        }
        return DoorTriggerOutcome.None
    }

    private fun buildZones(): Map<Int, List<DoorTriggerZone>> {
        val map = LinkedHashMap<Int, List<DoorTriggerZone>>()
        val midCol = floor.roomColumns / 2
        val midRow = floor.roomRows / 2
        for (room in graph.rooms) {
            val origin = floor.roomOrigins[room.id] ?: continue
            val list = graph.edgesFrom(room.id).map { edge ->
                val box = when (edge.direction) {
                    CardinalDirection.North -> BoundingBox(
                        (origin.column + midCol - 1) * tileSize,
                        origin.row * tileSize,
                        tileSize * 2f,
                        tileSize,
                    )
                    CardinalDirection.South -> BoundingBox(
                        (origin.column + midCol - 1) * tileSize,
                        (origin.row + floor.roomRows - 1) * tileSize,
                        tileSize * 2f,
                        tileSize,
                    )
                    CardinalDirection.West -> BoundingBox(
                        origin.column * tileSize,
                        (origin.row + midRow - 1) * tileSize,
                        tileSize,
                        tileSize * 2f,
                    )
                    CardinalDirection.East -> BoundingBox(
                        (origin.column + floor.roomColumns - 1) * tileSize,
                        (origin.row + midRow - 1) * tileSize,
                        tileSize,
                        tileSize * 2f,
                    )
                }
                DoorTriggerZone(room.id, edge.toId, edge.direction, box)
            }
            map[room.id] = list
        }
        return map
    }
}

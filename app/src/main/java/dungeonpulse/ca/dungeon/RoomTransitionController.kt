package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Vector2

/**
 * Tracks the hero's active room, computes world bounds, and drives the brief room-enter motion.
 */
class RoomTransitionController(
    private val graph: RoomGraph,
    private val floor: StitchedFloor,
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
    private val enterMotionDuration: Float = 0.45f,
    private val onEnterRoom: (RoomNode) -> Unit = {},
) {
    /** Currently active room ID. */
    var activeRoomId: Int = graph.startRoom?.id ?: graph.rooms.first().id
        private set

    /** Normalized 0..1 progress of the current room-enter motion (1 = settled). */
    var enterMotionProgress: Float = 1f
        private set

    /** World rectangle of [roomId] inside the stitched floor. */
    fun roomWorldBounds(roomId: Int = activeRoomId): BoundingBox {
        val origin = requireNotNull(floor.roomOrigins[roomId]) { "Unknown roomId=$roomId" }
        return BoundingBox(
            x = origin.column * tileSize,
            y = origin.row * tileSize,
            width = floor.roomColumns * tileSize,
            height = floor.roomRows * tileSize,
        )
    }

    /** Computes the safe spawn point just inside [targetRoomId] when arriving from [entryDirection]. */
    fun entryPoint(targetRoomId: Int, entryDirection: CardinalDirection): Vector2 {
        val bounds = roomWorldBounds(targetRoomId)
        val inset = tileSize * 1.5f
        return when (entryDirection) {
            CardinalDirection.East -> Vector2(bounds.left + inset, bounds.centerY)
            CardinalDirection.West -> Vector2(bounds.right - inset, bounds.centerY)
            CardinalDirection.South -> Vector2(bounds.centerX, bounds.top + inset)
            CardinalDirection.North -> Vector2(bounds.centerX, bounds.bottom - inset)
        }
    }

    /** Transitions to [targetRoomId], resetting [enterMotionProgress] and notifying [onEnterRoom]. */
    fun enterRoom(targetRoomId: Int): RoomNode {
        val room = requireNotNull(graph.room(targetRoomId)) { "Unknown roomId=$targetRoomId" }
        activeRoomId = targetRoomId
        enterMotionProgress = 0f
        onEnterRoom(room)
        return room
    }

    /** Advances the room-enter motion timer. */
    fun update(deltaSeconds: Float) {
        if (enterMotionProgress < 1f) {
            val step = deltaSeconds.coerceAtLeast(0f) / enterMotionDuration.coerceAtLeast(0.01f)
            enterMotionProgress = (enterMotionProgress + step).coerceAtMost(1f)
        }
    }
}

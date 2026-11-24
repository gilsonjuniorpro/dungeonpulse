package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell

/**
 * Full floor grid stitched from a [RoomGraph], mapping each room ID to its top-left tile origin.
 */
data class StitchedFloor(
    val blueprint: RoomBlueprint,
    val roomOrigins: Map<Int, GridCell>,
    val roomColumns: Int,
    val roomRows: Int,
) {
    /** Returns the center [GridCell] of [roomId] inside the stitched floor grid. */
    fun roomCenterCell(roomId: Int): GridCell {
        val origin = requireNotNull(roomOrigins[roomId]) { "Unknown roomId=$roomId" }
        return GridCell(origin.column + roomColumns / 2, origin.row + roomRows / 2)
    }
}

/**
 * Carves doorway tiles on connected room edges and stitches a [RoomGraph] into one orthogonal grid.
 */
object CorridorStitcher {
    /** Carves [TileKind.Door] openings on [room]'s perimeter for each outgoing [CardinalDirection]. */
    fun carveDoorways(room: RoomNode, directions: Set<CardinalDirection>): RoomBlueprint {
        val bp = room.blueprint
        val midCol = bp.columns / 2
        val midRow = bp.rows / 2
        val edits = LinkedHashMap<GridCell, TileKind>()

        if (CardinalDirection.North in directions) {
            edits[GridCell(midCol - 1, 0)] = TileKind.Door
            edits[GridCell(midCol, 0)] = TileKind.Door
        }
        if (CardinalDirection.South in directions) {
            edits[GridCell(midCol - 1, bp.rows - 1)] = TileKind.Door
            edits[GridCell(midCol, bp.rows - 1)] = TileKind.Door
        }
        if (CardinalDirection.West in directions) {
            edits[GridCell(0, midRow - 1)] = TileKind.Door
            edits[GridCell(0, midRow)] = TileKind.Door
        }
        if (CardinalDirection.East in directions) {
            edits[GridCell(bp.columns - 1, midRow - 1)] = TileKind.Door
            edits[GridCell(bp.columns - 1, midRow)] = TileKind.Door
        }

        if (room.kind == RoomKind.Boss) {
            edits[GridCell(midCol, midRow)] = TileKind.Exit
        }

        return bp.withTiles(edits)
    }

    /** Stitches all rooms of [graph] into a single [StitchedFloor] grid with aligned doorways. */
    fun stitch(graph: RoomGraph): StitchedFloor {
        require(graph.rooms.isNotEmpty()) { "Cannot stitch an empty RoomGraph" }
        val roomCols = graph.rooms.first().blueprint.columns
        val roomRows = graph.rooms.first().blueprint.rows

        val minGx = graph.rooms.minOf { it.gridX }
        val maxGx = graph.rooms.maxOf { it.gridX }
        val minGy = graph.rooms.minOf { it.gridY }
        val maxGy = graph.rooms.maxOf { it.gridY }

        val totalCols = (maxGx - minGx + 1) * roomCols
        val totalRows = (maxGy - minGy + 1) * roomRows
        val tiles = Array(totalCols * totalRows) { TileKind.Empty }
        val origins = LinkedHashMap<Int, GridCell>(graph.rooms.size)

        for (room in graph.rooms) {
            val dirs = graph.edgesFrom(room.id).map { it.direction }.toSet()
            val carved = carveDoorways(room, dirs)
            val originCol = (room.gridX - minGx) * roomCols
            val originRow = (room.gridY - minGy) * roomRows
            origins[room.id] = GridCell(originCol, originRow)

            for (r in 0 until roomRows) {
                for (c in 0 until roomCols) {
                    val destCol = originCol + c
                    val destRow = originRow + r
                    tiles[destRow * totalCols + destCol] = carved.tileAt(c, r)
                }
            }
        }

        return StitchedFloor(
            blueprint = RoomBlueprint(totalCols, totalRows, tiles),
            roomOrigins = origins,
            roomColumns = roomCols,
            roomRows = roomRows,
        )
    }
}

package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind

/** Lightweight room cell displayed on the HUD minimap. */
data class MinimapCell(
    val roomId: Int,
    val gridX: Int,
    val gridY: Int,
    val kind: RoomKind,
    val visibility: RoomVisibility,
    val hasVaultKey: Boolean,
) {
    val isCurrent: Boolean get() = visibility == RoomVisibility.Active
}

/** Lightweight doorway link between two visible minimap rooms. */
data class MinimapLink(
    val fromId: Int,
    val toId: Int,
    val doorState: DoorState,
)

/** Immutable minimap frame snapshot consumed by `MinimapHudNode`. */
data class MinimapSnapshot(
    val cells: List<MinimapCell>,
    val links: List<MinimapLink>,
)

/**
 * Projects [RoomGraph] + [RoomVisibilityMap] + [DoorController] into a renderable [MinimapSnapshot].
 */
object MinimapModel {
    /** Builds a snapshot containing only rooms that are not [RoomVisibility.Unseen]. */
    fun buildSnapshot(
        graph: RoomGraph,
        visibilityMap: RoomVisibilityMap,
        doors: DoorController,
        clearedRooms: Set<Int> = emptySet(),
    ): MinimapSnapshot {
        val visibleIds = HashSet<Int>()
        val cells = ArrayList<MinimapCell>()
        for (room in graph.rooms) {
            val vis = visibilityMap.visibility(room.id)
            if (vis == RoomVisibility.Unseen) continue
            visibleIds += room.id
            cells += MinimapCell(
                roomId = room.id,
                gridX = room.gridX,
                gridY = room.gridY,
                kind = room.kind,
                visibility = vis,
                hasVaultKey = room.grantsVaultKey && room.id !in clearedRooms,
            )
        }

        val seenEdges = HashSet<Pair<Int, Int>>()
        val links = ArrayList<MinimapLink>()
        for (edge in graph.edges) {
            if (edge.fromId !in visibleIds || edge.toId !in visibleIds) continue
            val pair = minOf(edge.fromId, edge.toId) to maxOf(edge.fromId, edge.toId)
            if (!seenEdges.add(pair)) continue
            links += MinimapLink(pair.first, pair.second, doors.state(pair.first, pair.second))
        }
        return MinimapSnapshot(cells, links)
    }
}

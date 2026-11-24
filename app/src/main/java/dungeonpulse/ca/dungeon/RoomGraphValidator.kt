package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind

/** Result of validating a [RoomGraph]. */
data class RoomGraphValidation(
    val errors: List<String>,
) {
    /** True when the graph satisfies every structural and progression invariant. */
    val isValid: Boolean get() = errors.isEmpty()
}

/**
 * Validates that a [RoomGraph] is connected, symmetric, and progression-solvable.
 */
object RoomGraphValidator {
    /** Runs all structural and key-solvability checks on [graph]. */
    fun validate(graph: RoomGraph): RoomGraphValidation {
        val errors = ArrayList<String>()
        val start = graph.startRoom
        if (start == null) {
            errors += "Missing Start room"
        }
        val boss = graph.bossRoom
        if (boss == null) {
            errors += "Missing Boss room"
        }

        // Check coordinate uniqueness.
        val coords = HashSet<Pair<Int, Int>>()
        for (room in graph.rooms) {
            if (!coords.add(room.gridX to room.gridY)) {
                errors += "Duplicate room coordinates (${room.gridX},${room.gridY})"
            }
        }

        // Check edge symmetry and valid endpoints.
        for (edge in graph.edges) {
            val from = graph.room(edge.fromId)
            val to = graph.room(edge.toId)
            if (from == null || to == null) {
                errors += "Edge ${edge.fromId}->${edge.toId} references missing room"
                continue
            }
            val reverse = graph.edge(edge.toId, edge.direction.opposite())
            if (reverse == null || reverse.toId != edge.fromId) {
                errors += "Edge ${edge.fromId}->${edge.toId} (${edge.direction}) lacks symmetric reverse edge"
            }
        }

        // Reachability BFS ignoring locks (structural connectivity).
        if (start != null) {
            val visited = bfs(graph, start.id, allowLocked = true)
            if (visited.size != graph.rooms.size) {
                errors += "Graph has ${graph.rooms.size - visited.size} unreachable orphan room(s)"
            }
            if (boss != null && boss.id !in visited) {
                errors += "Boss room ${boss.id} is not reachable from Start"
            }

            // Key-solvability check: simulate collecting keys before crossing locked doors.
            val unlockedReachable = simulateKeyReachability(graph, start.id)
            if (boss != null && boss.id !in unlockedReachable) {
                errors += "Boss room ${boss.id} is soft-locked behind an unobtainable key"
            }
        }

        return RoomGraphValidation(errors)
    }

    private fun bfs(graph: RoomGraph, startId: Int, allowLocked: Boolean): Set<Int> {
        val visited = LinkedHashSet<Int>()
        val queue = ArrayDeque<Int>()
        visited += startId
        queue.addLast(startId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (edge in graph.edgesFrom(current)) {
                if (!allowLocked && edge.requiresKey) continue
                if (visited.add(edge.toId)) {
                    queue.addLast(edge.toId)
                }
            }
        }
        return visited
    }

    private fun simulateKeyReachability(graph: RoomGraph, startId: Int): Set<Int> {
        val visited = LinkedHashSet<Int>()
        val collectedKeyRooms = HashSet<Int>()
        val unlockedEdges = HashSet<Pair<Int, Int>>()
        var availableKeys = 0
        visited += startId
        var progress = true
        while (progress) {
            progress = false
            val snapshot = visited.toList()
            for (roomId in snapshot) {
                val node = graph.room(roomId) ?: continue
                if (node.grantsVaultKey && collectedKeyRooms.add(roomId)) {
                    availableKeys++
                    progress = true
                }
                for (edge in graph.edgesFrom(roomId)) {
                    val keyPair = minOf(edge.fromId, edge.toId) to maxOf(edge.fromId, edge.toId)
                    if (edge.requiresKey && keyPair !in unlockedEdges) {
                        if (availableKeys > 0) {
                            availableKeys--
                            unlockedEdges += keyPair
                            progress = true
                        } else {
                            continue
                        }
                    }
                    if (visited.add(edge.toId)) {
                        progress = true
                    }
                }
            }
        }
        return visited
    }
}

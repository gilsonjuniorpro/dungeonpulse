package dungeonpulse.ca.gameplay

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.path.AStar
import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.GridCell
import dungeonpulse.ca.pulse.path.Manhattan
import dungeonpulse.ca.pulse.path.toWaypoints
import kotlin.math.floor
import kotlin.math.hypot

/**
 * Enemy grid navigator backed by Pulse [AStar] on a [BooleanGrid].
 *
 * Caches world-space waypoints and throttles replanning so dozens of enemies can chase smoothly
 * without per-frame A* spikes.
 */
class PathNavigator(
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
    private val replanIntervalSeconds: Float = 0.25f,
    private val waypointReachRadius: Float = 10f,
) {
    private var waypoints: List<Pair<Float, Float>> = emptyList()
    private var currentIndex: Int = 0
    private var timeUntilReplan: Float = 0f

    /** Number of remaining waypoints along the cached path. */
    val remainingWaypoints: Int get() = (waypoints.size - currentIndex).coerceAtLeast(0)

    /** True when a valid path is cached and has waypoints left. */
    val hasPath: Boolean get() = currentIndex < waypoints.size

    /** Forces an immediate A* search on [grid] from ([fromX], [fromY]) to ([toX], [toY]). */
    fun planNow(
        grid: BooleanGrid,
        fromX: Float,
        fromY: Float,
        toX: Float,
        toY: Float,
    ): List<Pair<Float, Float>> {
        val start = GridCell(floor(fromX / tileSize).toInt(), floor(fromY / tileSize).toInt())
        val goal = GridCell(floor(toX / tileSize).toInt(), floor(toY / tileSize).toInt())
        val cells = AStar(grid, heuristic = Manhattan, allowDiagonal = false).find(start, goal)
        waypoints = cells.toWaypoints(tileSize, tileSize)
        currentIndex = if (waypoints.size > 1) 1 else 0
        timeUntilReplan = replanIntervalSeconds
        return waypoints
    }

    /**
     * Computes a normalized steering direction `(dirX, dirY)` toward the next waypoint, replanning
     * on [grid] whenever the throttle timer expires or the path is exhausted.
     */
    fun nextDirection(
        grid: BooleanGrid,
        currentX: Float,
        currentY: Float,
        targetX: Float,
        targetY: Float,
        deltaSeconds: Float,
    ): Pair<Float, Float> {
        timeUntilReplan -= deltaSeconds.coerceAtLeast(0f)
        if (timeUntilReplan <= 0f || !hasPath) {
            planNow(grid, currentX, currentY, targetX, targetY)
        }
        while (currentIndex < waypoints.size) {
            val (wx, wy) = waypoints[currentIndex]
            val dist = hypot((wx - currentX).toDouble(), (wy - currentY).toDouble()).toFloat()
            if (dist <= waypointReachRadius) {
                currentIndex++
            } else {
                return (wx - currentX) / dist to (wy - currentY) / dist
            }
        }
        return 0f to 0f
    }

    /** Clears cached waypoints. */
    fun clear() {
        waypoints = emptyList()
        currentIndex = 0
        timeUntilReplan = 0f
    }
}

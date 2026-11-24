/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.path

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Integer cell on a 2D grid used by [AStar].
 *
 * @property column X index
 * @property row Y index
 */
data class GridCell(
    val column: Int,
    val row: Int,
)

/** Cost estimate from a cell toward a goal. */
fun interface Heuristic {
    /**
     * Estimated remaining cost from [from] to [to].
     *
     * @param from current cell
     * @param to goal cell
     */
    fun estimate(from: GridCell, to: GridCell): Float
}

/** Manhattan distance (4-way grids). */
object Manhattan : Heuristic {
    override fun estimate(from: GridCell, to: GridCell): Float =
        (abs(from.column - to.column) + abs(from.row - to.row)).toFloat()
}

/** Euclidean distance (8-way grids). */
object Euclidean : Heuristic {
    override fun estimate(from: GridCell, to: GridCell): Float {
        val dx = (from.column - to.column).toFloat()
        val dy = (from.row - to.row).toFloat()
        return sqrt(dx * dx + dy * dy)
    }
}

/**
 * Walkability map for [AStar].
 */
interface GridMap {
    /** Inclusive column count. */
    val columns: Int

    /** Inclusive row count. */
    val rows: Int

    /**
     * Returns true when a walker may occupy [cell].
     *
     * @param cell grid cell
     */
    fun isWalkable(cell: GridCell): Boolean
}

/**
 * Dense boolean grid.
 *
 * @param columns width
 * @param rows height
 * @param walkable true = open, indexed `row * columns + column`
 */
class BooleanGrid(
    override val columns: Int,
    override val rows: Int,
    private val walkable: BooleanArray,
) : GridMap {
    override fun isWalkable(cell: GridCell): Boolean {
        if (cell.column !in 0 until columns || cell.row !in 0 until rows) return false
        return walkable[cell.row * columns + cell.column]
    }

    companion object {
        /**
         * Builds an open grid of [columns] by [rows], then marks [blocked] cells closed.
         *
         * @param columns width
         * @param rows height
         * @param blocked walls
         */
        fun open(columns: Int, rows: Int, blocked: Set<GridCell> = emptySet()): BooleanGrid {
            val walkable = BooleanArray(columns * rows) { true }
            for (cell in blocked) {
                if (cell.column in 0 until columns && cell.row in 0 until rows) {
                    walkable[cell.row * columns + cell.column] = false
                }
            }
            return BooleanGrid(columns, rows, walkable)
        }
    }
}

/**
 * A* pathfinder for orthogonal or 8-way grids.
 *
 * Typical use:
 * ```
 * val path = AStar(map).find(GridCell(0, 0), GridCell(7, 3))
 * ```
 *
 * @param map walkability
 * @param heuristic estimate toward the goal
 * @param allowDiagonal when true, also steps to corner neighbors
 */
class AStar(
    private val map: GridMap,
    private val heuristic: Heuristic = Manhattan,
    private val allowDiagonal: Boolean = false,
) {
    /**
     * Returns a path from [start] to [goal], including both ends, or empty when none exists.
     *
     * @param start origin
     * @param goal destination
     */
    fun find(start: GridCell, goal: GridCell): List<GridCell> {
        if (!map.isWalkable(start) || !map.isWalkable(goal)) return emptyList()
        if (start == goal) return listOf(start)
        val open = PriorityQueue<Node>(compareBy { it.f })
        val bestG = HashMap<GridCell, Float>()
        val cameFrom = HashMap<GridCell, GridCell>()
        open += Node(start, 0f, heuristic.estimate(start, goal))
        bestG[start] = 0f
        val closed = HashSet<GridCell>()
        while (open.isNotEmpty()) {
            val current = open.poll() ?: break
            if (current.cell in closed) continue
            if (current.cell == goal) return unwind(cameFrom, goal)
            closed += current.cell
            for (neighbor in neighbors(current.cell)) {
                if (!map.isWalkable(neighbor) || neighbor in closed) continue
                val step = if (neighbor.column != current.cell.column && neighbor.row != current.cell.row) {
                    1.4142135f
                } else {
                    1f
                }
                val tentative = current.g + step
                val previous = bestG[neighbor]
                if (previous != null && tentative >= previous) continue
                bestG[neighbor] = tentative
                cameFrom[neighbor] = current.cell
                open += Node(neighbor, tentative, tentative + heuristic.estimate(neighbor, goal))
            }
        }
        return emptyList()
    }

    private fun neighbors(cell: GridCell): List<GridCell> {
        val result = ArrayList<GridCell>(8)
        result += GridCell(cell.column + 1, cell.row)
        result += GridCell(cell.column - 1, cell.row)
        result += GridCell(cell.column, cell.row + 1)
        result += GridCell(cell.column, cell.row - 1)
        if (allowDiagonal) {
            result += GridCell(cell.column + 1, cell.row + 1)
            result += GridCell(cell.column - 1, cell.row + 1)
            result += GridCell(cell.column + 1, cell.row - 1)
            result += GridCell(cell.column - 1, cell.row - 1)
        }
        return result
    }

    private fun unwind(cameFrom: Map<GridCell, GridCell>, goal: GridCell): List<GridCell> {
        val path = ArrayDeque<GridCell>()
        var cursor: GridCell? = goal
        while (cursor != null) {
            path.addFirst(cursor)
            cursor = cameFrom[cursor]
        }
        return path.toList()
    }

    private data class Node(
        val cell: GridCell,
        val g: Float,
        val f: Float,
    )
}

/**
 * Converts a list of [GridCell]s into world waypoints.
 *
 * @param tileWidth cell width in pixels
 * @param tileHeight cell height in pixels
 * @param originX world X of column 0
 * @param originY world Y of row 0
 */
fun List<GridCell>.toWaypoints(
    tileWidth: Float,
    tileHeight: Float,
    originX: Float = 0f,
    originY: Float = 0f,
): List<Pair<Float, Float>> = map { cell ->
    originX + (cell.column + 0.5f) * tileWidth to originY + (cell.row + 0.5f) * tileHeight
}

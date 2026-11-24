package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.math.Vector2
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot

/** Result of resolving a movement step against solid dungeon tiles. */
data class MoveResolution(
    val x: Float,
    val y: Float,
    val hitX: Boolean,
    val hitY: Boolean,
) {
    /** True when either axis collided with a solid tile. */
    val collided: Boolean get() = hitX || hitY
}

/**
 * Resolves actor center displacement against a [RoomBlueprint] grid with axis-separated wall sliding.
 *
 * Large steps (such as dashes) are automatically subdivided so actors cannot tunnel through walls.
 */
class TileCollider(
    private val blueprint: RoomBlueprint,
    private val tileSize: Float = DungeonPlayfield.TILE_SIZE,
    private val isDoorPassable: (column: Int, row: Int) -> Boolean = { _, _ -> true },
) {
    /**
     * Moves an actor centered at ([x], [y]) with collision [halfExtent] by ([dx], [dy]).
     */
    fun move(
        x: Float,
        y: Float,
        dx: Float,
        dy: Float,
        halfExtent: Float,
    ): MoveResolution {
        val distance = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        val maxStep = (tileSize * 0.25f).coerceAtLeast(4f)
        val steps = ceil((distance / maxStep).toDouble()).toInt().coerceAtLeast(1)
        val stepX = dx / steps
        val stepY = dy / steps

        var curX = x
        var curY = y
        var hitX = false
        var hitY = false

        repeat(steps) {
            if (stepX != 0f) {
                val nextX = curX + stepX
                if (overlapsSolid(nextX, curY, halfExtent)) {
                    hitX = true
                    curX = snapX(nextX, stepX, halfExtent)
                } else {
                    curX = nextX
                }
            }
            if (stepY != 0f) {
                val nextY = curY + stepY
                if (overlapsSolid(curX, nextY, halfExtent)) {
                    hitY = true
                    curY = snapY(nextY, stepY, halfExtent)
                } else {
                    curY = nextY
                }
            }
        }

        return MoveResolution(curX, curY, hitX, hitY)
    }

    /** Returns true when a square of half-size [halfExtent] centered at ([cx], [cy]) touches any solid tile. */
    fun overlapsSolid(cx: Float, cy: Float, halfExtent: Float): Boolean {
        val eps = 0.001f
        val minCol = floor((cx - halfExtent + eps) / tileSize).toInt()
        val maxCol = floor((cx + halfExtent - eps) / tileSize).toInt()
        val minRow = floor((cy - halfExtent + eps) / tileSize).toInt()
        val maxRow = floor((cy + halfExtent - eps) / tileSize).toInt()
        for (row in minRow..maxRow) {
            for (col in minCol..maxCol) {
                if (isTileSolid(col, row)) return true
            }
        }
        return false
    }

    /** Convenience overload writing resolved position into [out]. */
    fun moveInto(x: Float, y: Float, dx: Float, dy: Float, halfExtent: Float, out: Vector2): MoveResolution {
        val res = move(x, y, dx, dy, halfExtent)
        out.set(res.x, res.y)
        return res
    }

    private fun isTileSolid(col: Int, row: Int): Boolean {
        if (!blueprint.inBounds(col, row)) return true
        val kind = blueprint.tileAt(col, row)
        return kind.isSolid(doorsOpen = isDoorPassable(col, row))
    }

    private fun snapX(attemptedX: Float, stepX: Float, halfExtent: Float): Float {
        return if (stepX > 0f) {
            val hitCol = floor((attemptedX + halfExtent - 0.001f) / tileSize).toInt()
            hitCol * tileSize - halfExtent - 0.01f
        } else {
            val hitCol = floor((attemptedX - halfExtent + 0.001f) / tileSize).toInt()
            (hitCol + 1) * tileSize + halfExtent + 0.01f
        }
    }

    private fun snapY(attemptedY: Float, stepY: Float, halfExtent: Float): Float {
        return if (stepY > 0f) {
            val hitRow = floor((attemptedY + halfExtent - 0.001f) / tileSize).toInt()
            hitRow * tileSize - halfExtent - 0.01f
        } else {
            val hitRow = floor((attemptedY - halfExtent + 0.001f) / tileSize).toInt()
            (hitRow + 1) * tileSize + halfExtent + 0.01f
        }
    }
}

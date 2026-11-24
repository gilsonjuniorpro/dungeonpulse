package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot

/**
 * Tile-based line-of-sight query for ranged attacks and enemy awareness.
 */
object LineOfSight {
    /**
     * Returns true when no projectile-blocking tile (`Wall`, `Pillar`, `Torch`) lies between
     * ([fromX], [fromY]) and ([toX], [toY]) on [blueprint].
     */
    fun hasClearSight(
        blueprint: RoomBlueprint,
        fromX: Float,
        fromY: Float,
        toX: Float,
        toY: Float,
        tileSize: Float = DungeonPlayfield.TILE_SIZE,
    ): Boolean {
        val dx = toX - fromX
        val dy = toY - fromY
        val distance = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (distance <= 1f) return true
        val stepSize = (tileSize * 0.25f).coerceAtLeast(4f)
        val steps = ceil((distance / stepSize).toDouble()).toInt().coerceAtLeast(1)
        for (i in 1 until steps) {
            val t = i.toFloat() / steps
            val sx = fromX + dx * t
            val sy = fromY + dy * t
            val col = floor(sx / tileSize).toInt()
            val row = floor(sy / tileSize).toInt()
            if (!blueprint.inBounds(col, row)) return false
            if (blueprint.tileAt(col, row).blocksProjectiles) return false
        }
        return true
    }
}

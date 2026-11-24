package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.collide.SpatialHash
import dungeonpulse.ca.pulse.math.BoundingBox

/**
 * Spatial broadphase wrapping Pulse [SpatialHash] for fast dungeon actor, projectile, and loot lookups.
 */
class DungeonSpatialIndex(
    cellSize: Float = DungeonPlayfield.TILE_SIZE * 2f,
) {
    private val hash = SpatialHash(cellSize)
    private val centers = HashMap<Int, Pair<Float, Float>>()

    /** Number of indexed entity IDs. */
    val size: Int get() = hash.size

    /** Inserts or moves entity [id] using its center ([cx], [cy]) and [halfWidth]/[halfHeight]. */
    fun upsert(id: Int, cx: Float, cy: Float, halfWidth: Float, halfHeight: Float = halfWidth) {
        centers[id] = cx to cy
        hash.insert(id, BoundingBox(cx - halfWidth, cy - halfHeight, halfWidth * 2f, halfHeight * 2f))
    }

    /** Removes entity [id] from the index. */
    fun remove(id: Int) {
        centers.remove(id)
        hash.remove(id)
    }

    /** Clears every tracked entity. */
    fun clear() {
        centers.clear()
        hash.clear()
    }

    /** Returns candidate entity IDs whose bounding box overlaps [box]. */
    fun queryBox(box: BoundingBox): List<Int> = hash.neighbors(box)

    /** Returns entity IDs whose centers lie within [radius] of ([cx], [cy]). */
    fun queryRadius(cx: Float, cy: Float, radius: Float): List<Int> {
        val rSq = radius * radius
        val candidates = hash.neighbors(BoundingBox(cx - radius, cy - radius, radius * 2f, radius * 2f))
        return candidates.filter { id ->
            val pos = centers[id] ?: return@filter false
            val dx = pos.first - cx
            val dy = pos.second - cy
            dx * dx + dy * dy <= rSq
        }
    }
}

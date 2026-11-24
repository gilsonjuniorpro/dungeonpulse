/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.collide

import dungeonpulse.ca.pulse.math.BoundingBox

/**
 * Uniform grid that returns nearby boxes in O(k) instead of O(n).
 *
 * Typical use:
 * ```
 * val hash = SpatialHash(64f)
 * hash.insert(shotId, shotBox)
 * hash.query(shipBox) { otherId -> test(otherId) }
 * ```
 *
 * @param cellSize world size of one bucket
 */
class SpatialHash(
    val cellSize: Float = 64f,
) {
    private val buckets = HashMap<Long, ArrayList<Int>>()
    private val boxes = HashMap<Int, BoundingBox>()

    /** Number of tracked ids. */
    val size: Int get() = boxes.size

    /**
     * Inserts or moves [id] to [box].
     *
     * @param id body id
     * @param box world box
     */
    fun insert(id: Int, box: BoundingBox) {
        remove(id)
        boxes[id] = box
        forEachCell(box) { key ->
            buckets.getOrPut(key) { ArrayList() }.add(id)
        }
    }

    /**
     * Drops [id] from the hash.
     *
     * @param id body id
     */
    fun remove(id: Int) {
        val box = boxes.remove(id) ?: return
        forEachCell(box) { key ->
            buckets[key]?.remove(id)
        }
    }

    /** Clears every bucket. */
    fun clear() {
        buckets.clear()
        boxes.clear()
    }

    /**
     * Visits every id whose box may overlap [box].
     *
     * @param box query rectangle
     * @param visitor callback; return false to stop
     */
    fun query(box: BoundingBox, visitor: (Int) -> Boolean) {
        val seen = HashSet<Int>()
        var running = true
        forEachCell(box) { key ->
            if (!running) return@forEachCell
            val bucket = buckets[key] ?: return@forEachCell
            for (id in bucket) {
                if (seen.add(id) && !visitor(id)) {
                    running = false
                    return@forEachCell
                }
            }
        }
    }

    /**
     * Collects candidate ids for [box].
     *
     * @param box query rectangle
     */
    fun neighbors(box: BoundingBox): List<Int> {
        val result = ArrayList<Int>()
        query(box) { id ->
            result += id
            true
        }
        return result
    }

    private fun forEachCell(box: BoundingBox, action: (Long) -> Unit) {
        val minColumn = floorDiv(box.left)
        val maxColumn = floorDiv(box.right)
        val minRow = floorDiv(box.top)
        val maxRow = floorDiv(box.bottom)
        for (row in minRow..maxRow) {
            for (column in minColumn..maxColumn) {
                action((column.toLong() shl 32) xor (row.toLong() and 0xFFFFFFFFL))
            }
        }
    }

    private fun floorDiv(value: Float): Int {
        val size = cellSize.coerceAtLeast(1f)
        return kotlin.math.floor(value / size).toInt()
    }
}

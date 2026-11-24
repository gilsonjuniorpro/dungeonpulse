/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.tile

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.gfx.TextureRegion
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * One named layer of tile indices. 0 means empty; values are tileset GIDs.
 *
 * @property name layer name
 * @property columns tiles across
 * @property rows tiles down
 * @property gids tile ids, row-major
 */
class TileLayer(
    val name: String,
    val columns: Int,
    val rows: Int,
    val gids: IntArray,
) {
    /**
     * Tile id at ([column], [row]), or 0 out of bounds.
     *
     * @param column X
     * @param row Y
     */
    fun gid(column: Int, row: Int): Int {
        if (column !in 0 until columns || row !in 0 until rows) return 0
        return gids[row * columns + column]
    }
}

/**
 * Orthogonal tile map drawn with camera culling.
 *
 * Typical use:
 * ```
 * val map = TileMap(32f, 32f, listOf(ground), tileset)
 * stage += map
 * ```
 *
 * @param tileWidth pixel width of one tile
 * @param tileHeight pixel height of one tile
 * @param layers draw order, first is back
 * @param tileset gid to region; missing gids are skipped
 */
class TileMap(
    val tileWidth: Float,
    val tileHeight: Float,
    val layers: List<TileLayer>,
    val tileset: Map<Int, TextureRegion>,
    val atlas: TextureAtlas? = null,
) : Node() {
    /** Pixel width of the map. */
    val pixelWidth: Float get() = (layers.maxOfOrNull { it.columns } ?: 0) * tileWidth

    /** Pixel height of the map. */
    val pixelHeight: Float get() = (layers.maxOfOrNull { it.rows } ?: 0) * tileHeight

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val left = camera.minX
        val top = camera.minY
        val right = camera.maxX
        val bottom = camera.maxY
        for (layer in layers) {
            val startColumn = (left / tileWidth).toInt().coerceAtLeast(0)
            val startRow = (top / tileHeight).toInt().coerceAtLeast(0)
            val endColumn = (right / tileWidth).toInt().coerceAtMost(layer.columns - 1)
            val endRow = (bottom / tileHeight).toInt().coerceAtMost(layer.rows - 1)
            for (row in startRow..endRow) {
                for (column in startColumn..endColumn) {
                    val gid = layer.gid(column, row)
                    if (gid == 0) continue
                    val region = tileset[gid] ?: continue
                    val sheet = atlas ?: region.atlas
                    val x = column * tileWidth
                    val y = row * tileHeight
                    if (sheet != null) {
                        drawContext.drawAtlas(sheet, region, x, y, tileWidth, tileHeight)
                    } else {
                        drawContext.fillRectangle(x, y, tileWidth, tileHeight)
                    }
                }
            }
        }
    }
}

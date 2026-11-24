package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Vector2
import kotlin.math.floor

/**
 * Shared virtual coordinate metrics for the Pulse dungeon viewport and tile grid.
 *
 * Uses a 16:9 landscape playfield (`960 x 540`) letterboxed onto any device aspect ratio.
 */
object DungeonPlayfield {
    /** Virtual camera width in world units. */
    const val WIDTH: Float = 960f

    /** Virtual camera height in world units. */
    const val HEIGHT: Float = 540f

    /** Square dungeon tile dimension in world units. */
    const val TILE_SIZE: Float = 48f

    /** Fixed simulation tick rate (Hz) for Pulse `FixedStep`. */
    const val TICKS_PER_SECOND: Int = 60

    /** Fixed tick duration in seconds. */
    const val FIXED_DT: Float = 1f / TICKS_PER_SECOND

    /** Inner padding keeping overlay controls clear of rounded corners and notches. */
    const val HUD_MARGIN_X: Float = 36f

    /** Vertical padding for top/bottom HUD chrome. */
    const val HUD_MARGIN_Y: Float = 24f

    /** Returns the usable inner HUD box inside the virtual camera. */
    fun hudSafeBounds(): BoundingBox = BoundingBox(
        x = HUD_MARGIN_X,
        y = HUD_MARGIN_Y,
        width = WIDTH - HUD_MARGIN_X * 2f,
        height = HEIGHT - HUD_MARGIN_Y * 2f,
    )

    /** Returns the world-space center of the tile at ([column], [row]). */
    fun tileCenter(column: Int, row: Int, out: Vector2 = Vector2()): Vector2 =
        out.set((column + 0.5f) * TILE_SIZE, (row + 0.5f) * TILE_SIZE)

    /** Converts a world X coordinate into its orthogonal tile column index. */
    fun worldToColumn(worldX: Float): Int = floor(worldX / TILE_SIZE).toInt()

    /** Converts a world Y coordinate into its orthogonal tile row index. */
    fun worldToRow(worldY: Float): Int = floor(worldY / TILE_SIZE).toInt()
}

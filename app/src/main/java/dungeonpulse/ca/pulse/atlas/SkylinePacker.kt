/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.atlas

/**
 * Rectangle packed by [SkylinePacker].
 *
 * @property x left
 * @property y top
 * @property width width
 * @property height height
 */
data class PackedRect(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
)

/**
 * Shelf (row) atlas packer. Places rectangles left-to-right, wrapping to a new row when needed.
 *
 * Typical use:
 * ```
 * val packer = SkylinePacker(512, 512)
 * val slot = packer.pack(64, 32)
 * ```
 *
 * @param pageWidth atlas width
 * @param pageHeight atlas height
 */
class SkylinePacker(
    val pageWidth: Int,
    val pageHeight: Int,
) {
    private var cursorX = 0
    private var cursorY = 0
    private var rowHeight = 0

    /**
     * Places a [width] x [height] rectangle, or null when it does not fit.
     *
     * @param width rect width
     * @param height rect height
     */
    fun pack(width: Int, height: Int): PackedRect? {
        if (width <= 0 || height <= 0 || width > pageWidth || height > pageHeight) return null
        if (cursorX + width > pageWidth) {
            cursorY += rowHeight
            cursorX = 0
            rowHeight = 0
        }
        if (cursorY + height > pageHeight) return null
        val rect = PackedRect(cursorX, cursorY, width, height)
        cursorX += width
        rowHeight = maxOf(rowHeight, height)
        return rect
    }
}

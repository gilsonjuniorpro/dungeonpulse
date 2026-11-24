/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

/**
 * Bit-flag alignment used to position nodes and text inside a box.
 *
 * Combine flags with `or`, e.g. `Align.LEFT or Align.TOP`. [offsetX] / [offsetY] convert flags
 * into a local origin inside a width×height box (y-down).
 *
 * Typical use:
 * ```
 * label.x = box.x + Align.offsetX(Align.CENTER, box.width)
 * ```
 */
object Align {
    /** No preference; treat as center. */
    const val NONE = 0

    /** Horizontal center. */
    const val CENTER = 1 shl 0

    /** Align to the left edge. */
    const val LEFT = 1 shl 1

    /** Align to the right edge. */
    const val RIGHT = 1 shl 2

    /** Align to the top edge. */
    const val TOP = 1 shl 3

    /** Align to the bottom edge. */
    const val BOTTOM = 1 shl 4

    /**
     * Returns true when [align] includes left.
     *
     * @param align bit flags
     */
    fun isLeft(align: Int): Boolean = (align and LEFT) != 0

    /**
     * Returns true when [align] includes right.
     *
     * @param align bit flags
     */
    fun isRight(align: Int): Boolean = (align and RIGHT) != 0

    /**
     * Returns true when [align] includes top.
     *
     * @param align bit flags
     */
    fun isTop(align: Int): Boolean = (align and TOP) != 0

    /**
     * Returns true when [align] includes bottom.
     *
     * @param align bit flags
     */
    fun isBottom(align: Int): Boolean = (align and BOTTOM) != 0

    /**
     * Returns true when [align] is horizontally centered (or has neither left nor right).
     *
     * @param align bit flags
     */
    fun isCenterHorizontal(align: Int): Boolean =
        (align and CENTER) != 0 || (!isLeft(align) && !isRight(align))

    /**
     * Returns true when [align] is vertically centered (or has neither top nor bottom).
     *
     * @param align bit flags
     */
    fun isCenterVertical(align: Int): Boolean =
        (align and CENTER) != 0 || (!isTop(align) && !isBottom(align))

    /**
     * X origin inside a box of [width] for [align].
     *
     * @param align bit flags
     * @param width box width
     */
    fun offsetX(align: Int, width: Float): Float = when {
        isLeft(align) -> 0f
        isRight(align) -> width
        else -> width * 0.5f
    }

    /**
     * Y origin inside a box of [height] for [align] (y-down).
     *
     * @param align bit flags
     * @param height box height
     */
    fun offsetY(align: Int, height: Float): Float = when {
        isTop(align) -> 0f
        isBottom(align) -> height
        else -> height * 0.5f
    }
}

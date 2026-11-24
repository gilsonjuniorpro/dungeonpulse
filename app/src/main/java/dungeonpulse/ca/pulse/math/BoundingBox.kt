/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

/**
 * Axis-aligned rectangle in y-down space (Android screen convention).
 *
 * [x] and [y] are the top-left corner. [width] and [height] extend right and down.
 * Use this for camera bounds, hotspots, and [dungeonpulse.ca.pulse.collide.Collision] tests.
 *
 * Typical use:
 * ```
 * val hit = BoundingBox(ship.x, ship.y, 32f, 24f)
 * if (hit.contains(touch.x, touch.y)) select(ship)
 * ```
 */
class BoundingBox(
    /** Left edge. */
    var x: Float = 0f,
    /** Top edge. */
    var y: Float = 0f,
    /** Horizontal size. */
    var width: Float = 0f,
    /** Vertical size. */
    var height: Float = 0f,
) {
    /** Left edge, equal to [x]. */
    val left: Float get() = x

    /** Top edge, equal to [y]. */
    val top: Float get() = y

    /** Right edge, `x + width`. */
    val right: Float get() = x + width

    /** Bottom edge, `y + height`. */
    val bottom: Float get() = y + height

    /** Horizontal center. */
    val centerX: Float get() = x + width * 0.5f

    /** Vertical center. */
    val centerY: Float get() = y + height * 0.5f

    /**
     * Replaces all four components.
     *
     * @param x left edge
     * @param y top edge
     * @param width horizontal size
     * @param height vertical size
     */
    fun set(x: Float, y: Float, width: Float, height: Float): BoundingBox {
        this.x = x
        this.y = y
        this.width = width
        this.height = height
        return this
    }

    /**
     * Copies every component from [other].
     *
     * @param other source box
     */
    fun set(other: BoundingBox): BoundingBox = set(other.x, other.y, other.width, other.height)

    /**
     * Keeps the current size and moves the center to ([centerX], [centerY]).
     *
     * @param centerX new horizontal center
     * @param centerY new vertical center
     */
    fun setCenter(centerX: Float, centerY: Float): BoundingBox {
        x = centerX - width * 0.5f
        y = centerY - height * 0.5f
        return this
    }

    /**
     * Returns true when the point sits inside or on the border of this box.
     *
     * @param x point x
     * @param y point y
     */
    fun contains(x: Float, y: Float): Boolean =
        x >= left && x <= right && y >= top && y <= bottom

    /**
     * Returns true when [point] sits inside or on the border of this box.
     *
     * @param point world or local point to test
     */
    fun contains(point: Vector2): Boolean = contains(point.x, point.y)

    /**
     * Returns true when this box shares any area with [other].
     *
     * @param other box to test
     */
    fun overlaps(other: BoundingBox): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top

    /**
     * Returns a new box centered on this one, scaled by [fraction] (1 keeps the full size).
     *
     * @param fraction size multiplier, clamped to 0..1
     */
    fun inset(fraction: Float): BoundingBox {
        val clamped = fraction.coerceIn(0f, 1f)
        val insetWidth = width * clamped
        val insetHeight = height * clamped
        return BoundingBox(centerX - insetWidth * 0.5f, centerY - insetHeight * 0.5f, insetWidth, insetHeight)
    }

    /** Returns a new box with the same components. */
    fun copy(): BoundingBox = BoundingBox(x, y, width, height)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BoundingBox) return false
        return x == other.x && y == other.y && width == other.width && height == other.height
    }

    override fun hashCode(): Int {
        var result = x.hashCode()
        result = 31 * result + y.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + height.hashCode()
        return result
    }

    override fun toString(): String = "BoundingBox($x, $y, $width x $height)"
}

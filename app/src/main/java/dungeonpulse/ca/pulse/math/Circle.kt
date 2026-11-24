/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

/**
 * Circle in y-down space, used for shots, pickups, and broad-phase tests.
 *
 * Pair with [dungeonpulse.ca.pulse.collide.Collision.overlaps] against another circle or a [BoundingBox].
 *
 * Typical use:
 * ```
 * val blast = Circle(x = bomb.x, y = bomb.y, radius = 48f)
 * if (blast.contains(enemy.x, enemy.y)) damage(enemy)
 * ```
 *
 * @param x center X
 * @param y center Y
 * @param radius distance from center to edge
 */
class Circle(
    var x: Float = 0f,
    var y: Float = 0f,
    var radius: Float = 0f,
) {
    /**
     * Moves the center to ([x], [y]).
     *
     * @param x center X
     * @param y center Y
     */
    fun setPosition(x: Float, y: Float): Circle {
        this.x = x
        this.y = y
        return this
    }

    /**
     * Returns true when the point sits inside or on the edge.
     *
     * @param pointX point X
     * @param pointY point Y
     */
    fun contains(pointX: Float, pointY: Float): Boolean {
        val deltaX = pointX - x
        val deltaY = pointY - y
        return deltaX * deltaX + deltaY * deltaY <= radius * radius
    }

    /**
     * Returns true when this circle overlaps or touches [other].
     *
     * @param other other circle
     */
    fun overlaps(other: Circle): Boolean {
        val deltaX = x - other.x
        val deltaY = y - other.y
        val combined = radius + other.radius
        return deltaX * deltaX + deltaY * deltaY <= combined * combined
    }

    /**
     * Tight axis-aligned box around this circle.
     */
    fun boundingBox(): BoundingBox =
        BoundingBox(x - radius, y - radius, radius * 2f, radius * 2f)

    /** Returns a new circle with the same components. */
    fun copy(): Circle = Circle(x, y, radius)
}

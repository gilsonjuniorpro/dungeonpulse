/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.collide

import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Circle
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.abs

/**
 * Geometric tests for Pulse. Independent of the scene graph so games can query raw boxes too.
 *
 * Use [overlaps] / [overlapsCircles] / [overlapsOriented] from shot vs ship checks.
 * For a one-shot "entered this frame" callback, use [Overlap] on a node instead.
 *
 * Typical use:
 * ```
 * if (Collision.overlapsCircles(shot.x, shot.y, 4f, enemy.x, enemy.y, 16f)) hit()
 * ```
 */
object Collision {
    private val firstOrigin = Vector2()
    private val secondOrigin = Vector2()

    /**
     * Returns true when two axis-aligned boxes overlap.
     *
     * @param first first box
     * @param second second box
     */
    fun overlaps(first: BoundingBox, second: BoundingBox): Boolean = first.overlaps(second)

    /**
     * Returns true when the point sits inside [box].
     *
     * @param x point X
     * @param y point Y
     * @param box box to test
     */
    fun contains(x: Float, y: Float, box: BoundingBox): Boolean = box.contains(x, y)

    /**
     * Overlap test where [first] is shrunk toward its center by [insetFraction].
     *
     * @param first box to inset
     * @param insetFraction size multiplier, 1 keeps full size
     * @param second other box
     */
    fun overlapsInset(first: BoundingBox, insetFraction: Float, second: BoundingBox): Boolean =
        first.inset(insetFraction).overlaps(second)

    /**
     * SAT test for two convex quads given as 4 corners each.
     *
     * @param first four corners of the first quad
     * @param second four corners of the second quad
     */
    fun overlapsQuads(first: Array<Vector2>, second: Array<Vector2>): Boolean {
        require(first.size == 4 && second.size == 4)
        return !separated(first, second) && !separated(second, first)
    }

    /**
     * Axis-aligned overlap using each node's world origin and the given sizes.
     *
     * @param first first node
     * @param firstWidth first local width
     * @param firstHeight first local height
     * @param second second node
     * @param secondWidth second local width
     * @param secondHeight second local height
     */
    fun overlapsNodes(
        first: Node,
        firstWidth: Float,
        firstHeight: Float,
        second: Node,
        secondWidth: Float,
        secondHeight: Float,
    ): Boolean {
        first.worldPoint(out = firstOrigin)
        second.worldPoint(out = secondOrigin)
        return BoundingBox(firstOrigin.x, firstOrigin.y, firstWidth, firstHeight)
            .overlaps(BoundingBox(secondOrigin.x, secondOrigin.y, secondWidth, secondHeight))
    }

    /**
     * Oriented box vs oriented box using each node's world transform.
     *
     * @param first first node
     * @param firstWidth first local width
     * @param firstHeight first local height
     * @param second second node
     * @param secondWidth second local width
     * @param secondHeight second local height
     */
    fun overlapsOriented(
        first: Node,
        firstWidth: Float,
        firstHeight: Float,
        second: Node,
        secondWidth: Float,
        secondHeight: Float,
    ): Boolean {
        val firstCorners = corners(first.worldTransform(), firstWidth, firstHeight)
        val secondCorners = corners(second.worldTransform(), secondWidth, secondHeight)
        return overlapsQuads(firstCorners, secondCorners)
    }

    /**
     * Returns true when two circles overlap or touch.
     *
     * @param firstX first center X
     * @param firstY first center Y
     * @param firstRadius first radius
     * @param secondX second center X
     * @param secondY second center Y
     * @param secondRadius second radius
     */
    fun overlapsCircles(
        firstX: Float,
        firstY: Float,
        firstRadius: Float,
        secondX: Float,
        secondY: Float,
        secondRadius: Float,
    ): Boolean {
        val deltaX = firstX - secondX
        val deltaY = firstY - secondY
        val radius = firstRadius + secondRadius
        return deltaX * deltaX + deltaY * deltaY <= radius * radius
    }

    /**
     * Returns true when two [Circle]s overlap or touch.
     *
     * @param first first circle
     * @param second second circle
     */
    fun overlaps(first: Circle, second: Circle): Boolean = first.overlaps(second)

    /**
     * Returns true when [circle] overlaps or touches [box].
     *
     * @param circle circle
     * @param box axis-aligned box
     */
    fun overlaps(circle: Circle, box: BoundingBox): Boolean {
        val closestX = circle.x.coerceIn(box.left, box.right)
        val closestY = circle.y.coerceIn(box.top, box.bottom)
        val deltaX = circle.x - closestX
        val deltaY = circle.y - closestY
        return deltaX * deltaX + deltaY * deltaY <= circle.radius * circle.radius
    }

    /**
     * Returns true when the segment from start to end hits [box].
     *
     * @param startX segment start X
     * @param startY segment start Y
     * @param endX segment end X
     * @param endY segment end Y
     * @param box box to test
     */
    fun intersectsSegment(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        box: BoundingBox,
    ): Boolean {
        if (box.contains(startX, startY) || box.contains(endX, endY)) return true
        return clips(startX, startY, endX, endY, box.left, box.top, box.right, box.top) ||
            clips(startX, startY, endX, endY, box.right, box.top, box.right, box.bottom) ||
            clips(startX, startY, endX, endY, box.right, box.bottom, box.left, box.bottom) ||
            clips(startX, startY, endX, endY, box.left, box.bottom, box.left, box.top)
    }

    /**
     * Returns the four world corners of a local rectangle of [width] by [height].
     *
     * @param matrix world transform
     * @param width local width
     * @param height local height
     */
    private fun corners(matrix: AffineMatrix, width: Float, height: Float): Array<Vector2> = arrayOf(
        matrix.transformPoint(0f, 0f),
        matrix.transformPoint(width, 0f),
        matrix.transformPoint(width, height),
        matrix.transformPoint(0f, height),
    )

    /**
     * Returns true when [first] and [second] are separated along any edge normal of [first].
     *
     * @param first first polygon
     * @param second second polygon
     */
    private fun separated(first: Array<Vector2>, second: Array<Vector2>): Boolean {
        for (index in first.indices) {
            val next = (index + 1) % first.size
            val normalX = first[next].y - first[index].y
            val normalY = first[index].x - first[next].x
            var minFirst = Float.POSITIVE_INFINITY
            var maxFirst = Float.NEGATIVE_INFINITY
            for (point in first) {
                val projection = point.x * normalX + point.y * normalY
                if (projection < minFirst) minFirst = projection
                if (projection > maxFirst) maxFirst = projection
            }
            var minSecond = Float.POSITIVE_INFINITY
            var maxSecond = Float.NEGATIVE_INFINITY
            for (point in second) {
                val projection = point.x * normalX + point.y * normalY
                if (projection < minSecond) minSecond = projection
                if (projection > maxSecond) maxSecond = projection
            }
            if (maxFirst < minSecond || maxSecond < minFirst) return true
        }
        return false
    }

    /**
     * Returns true when segment (x1,y1)-(x2,y2) intersects segment (x3,y3)-(x4,y4).
     */
    private fun clips(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x3: Float,
        y3: Float,
        x4: Float,
        y4: Float,
    ): Boolean {
        val denominator = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4)
        if (abs(denominator) < 1e-6f) return false
        val t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / denominator
        val u = ((x1 - x3) * (y1 - y2) - (y1 - y3) * (x1 - x2)) / denominator
        return t in 0f..1f && u in 0f..1f
    }
}

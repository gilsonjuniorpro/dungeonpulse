/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.collide

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node

/**
 * Per-frame overlap check between two sized nodes.
 *
 * Fires [onEnter] once when contact begins, not every frame while overlapping. Add it with
 * [dungeonpulse.ca.pulse.world.Node.addUpdater] (or [Pulse.addSystem]).
 *
 * Typical use:
 * ```
 * player.addUpdater(
 *     Overlap(player, 32f, 24f, star, 16f, 16f) { collect(star) },
 * )
 * ```
 *
 * @param first first node
 * @param firstWidth first local width
 * @param firstHeight first local height
 * @param second second node
 * @param secondWidth second local width
 * @param secondHeight second local height
 * @param inset size multiplier applied to the first box when not oriented
 * @param isOriented when true, uses rotated boxes
 * @param onExit called the frame overlap ends
 * @param onEnter called the frame overlap starts
 */
class Overlap(
    val first: Node,
    var firstWidth: Float,
    var firstHeight: Float,
    val second: Node,
    var secondWidth: Float,
    var secondHeight: Float,
    var inset: Float = 1f,
    var isOriented: Boolean = false,
    var onExit: () -> Unit = {},
    var onEnter: () -> Unit,
) : Updatable {
    /** When false, [update] does nothing. */
    var isEnabled: Boolean = true

    /** True while the two nodes currently overlap. */
    var isOverlapping: Boolean = false
        private set

    override fun update(deltaSeconds: Float) {
        if (!isEnabled) return
        val hit = if (isOriented) {
            Collision.overlapsOriented(first, firstWidth, firstHeight, second, secondWidth, secondHeight)
        } else {
            val firstOrigin = first.worldPoint()
            val secondOrigin = second.worldPoint()
            Collision.overlapsInset(
                BoundingBox(firstOrigin.x, firstOrigin.y, firstWidth, firstHeight),
                inset,
                BoundingBox(secondOrigin.x, secondOrigin.y, secondWidth, secondHeight),
            )
        }
        if (hit && !isOverlapping) onEnter()
        if (!hit && isOverlapping) onExit()
        isOverlapping = hit
    }
}

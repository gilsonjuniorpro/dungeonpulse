/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.view.Camera

/**
 * Line segment in local space, from the node origin to ([endX], [endY]).
 *
 * Use it for lasers, debug axes, and trajectory previews. Move and rotate the [Node] to place
 * the segment in the world; [endX]/[endY] stay in local space.
 *
 * Typical use:
 * ```
 * val beam = Line(endX = 120f, endY = 0f, thickness = 2f)
 * beam.color.set(1f, 0.3f, 0.2f)
 * ship += beam
 * ```
 *
 * @param endX local X of the far endpoint
 * @param endY local Y of the far endpoint
 * @param thickness stroke width
 */
open class Line(
    var endX: Float,
    var endY: Float,
    var thickness: Float = 1f,
) : Node() {
    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.strokeLine(0f, 0f, endX, endY, thickness)
    }
}

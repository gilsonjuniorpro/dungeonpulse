/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera

/**
 * Solid rectangle in local space, drawn from the node origin.
 *
 * Use it for health bars, hit-box debug, buttons, and placeholders until a [dungeonpulse.ca.pulse.gfx.Sprite]
 * is attached. Tint with [Node.color] or the constructor color.
 *
 * Typical use:
 * ```
 * val bar = Rectangle(64f, 8f, RgbaColor(0.2f, 0.9f, 0.3f))
 * bar.setPosition(16f, 16f)
 * overlay += bar
 * ```
 *
 * @param width local width
 * @param height local height
 * @param color fill color copied into [Node.color]
 */
open class Rectangle(
    var width: Float,
    var height: Float,
    color: RgbaColor = RgbaColor.white(),
) : Node() {
    init {
        this.color.set(color)
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.fillRectangle(0f, 0f, width, height)
    }
}

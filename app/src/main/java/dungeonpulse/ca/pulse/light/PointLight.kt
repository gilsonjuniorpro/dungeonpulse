/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.light

import dungeonpulse.ca.pulse.gfx.BlendMode
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.hypot

/**
 * Additive 2D point light. Draw after the world with [BlendMode.Add].
 *
 * @param radius world radius
 * @param rings concentric discs approximating a falloff
 */
class PointLight(
    var radius: Float,
    var rings: Int = 6,
) : Node() {
    init {
        blend = BlendMode.Add
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.setBlend(BlendMode.Add)
        val ringsCount = rings.coerceAtLeast(1)
        for (index in ringsCount downTo 1) {
            val fraction = index / ringsCount.toFloat()
            val alpha = color.alpha * (1f - fraction) / ringsCount
            drawContext.setColor(RgbaColor(color.red, color.green, color.blue, alpha))
            drawContext.fillCircle(0f, 0f, radius * fraction)
        }
        drawContext.setBlend(BlendMode.Alpha)
    }

    /**
     * Light intensity at a world point (0..1).
     *
     * @param worldX X
     * @param worldY Y
     */
    fun intensityAt(worldX: Float, worldY: Float): Float {
        val origin = worldPoint()
        val distance = hypot((worldX - origin.x).toDouble(), (worldY - origin.y).toDouble()).toFloat()
        return (1f - distance / radius.coerceAtLeast(1f)).coerceIn(0f, 1f) * color.alpha
    }
}

/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.debug

import spacewar.ca.pulse.Updatable
import spacewar.ca.pulse.gfx.DrawContext
import spacewar.ca.pulse.math.BoundingBox
import spacewar.ca.pulse.math.RgbaColor
import spacewar.ca.pulse.view.Camera
import spacewar.ca.pulse.world.Node

/**
 * FPS sample taken from [spacewar.ca.pulse.Pulse.framesPerSecond].
 *
 * @param pulse runtime
 */
class FpsMeter(
    private val readFps: () -> Int,
) : Updatable {
    /** Last completed FPS window. */
    var fps: Int = 0
        private set

    override fun update(deltaSeconds: Float) {
        fps = readFps()
    }
}

/**
 * Draws an axis-aligned box in world space. Attach for hitbox debugging.
 *
 * @param width local width
 * @param height local height
 */
class HitboxGizmo(
    var width: Float,
    var height: Float,
    var tint: RgbaColor = RgbaColor(0.2f, 1f, 0.3f, 0.35f),
) : Node() {
    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.setColor(tint)
        drawContext.strokeRectangle(0f, 0f, width, height, 1.5f)
    }

    fun box(): BoundingBox {
        val origin = worldPoint()
        return BoundingBox(origin.x, origin.y, width, height)
    }
}

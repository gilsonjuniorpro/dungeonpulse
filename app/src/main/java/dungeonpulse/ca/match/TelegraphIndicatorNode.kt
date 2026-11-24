package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/** Active circular ground attack warning rendered by [TelegraphIndicatorNode]. */
data class GroundTelegraph(
    val x: Float,
    val y: Float,
    val radius: Float,
    val progress: Float,
)

/**
 * Floor-layer Pulse [Node] drawing readable crimson telegraph rings before heavy enemy attacks.
 */
class TelegraphIndicatorNode(
    private val telegraphsProvider: () -> List<GroundTelegraph>,
) : Node() {
    private val outerColor = RgbaColor(0.878f, 0.310f, 0.373f, 0.28f)
    private val innerColor = RgbaColor(0.878f, 0.310f, 0.373f, 0.56f)

    init {
        zIndex = 5
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val list = telegraphsProvider()
        for (t in list) {
            val p = t.progress.coerceIn(0f, 1f)
            drawContext.setColor(outerColor)
            drawContext.fillCircle(t.x, t.y, t.radius)
            if (p > 0.02f) {
                drawContext.setColor(innerColor)
                drawContext.fillCircle(t.x, t.y, t.radius * p)
            }
        }
    }
}

package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroVitals
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.sin

/**
 * Top-left overlay HUD node rendering hero HP, shield, and dash energy bars.
 */
class VitalsHudNode(
    private val vitals: HeroVitals,
) : Node() {
    private val safe = DungeonPlayfield.hudSafeBounds()
    private val barX = safe.left + 8f
    private val barY = safe.top + 8f
    private val barWidth = 196f

    private val trackColor = RgbaColor(0.051f, 0.067f, 0.090f, 0.85f)
    private val hpHealthy = RgbaColor(0.878f, 0.310f, 0.373f, 1f)
    private val shieldColor = RgbaColor(0.220f, 0.910f, 0.839f, 0.92f)
    private val energyColor = RgbaColor(0.725f, 0.545f, 0.298f, 0.92f)
    private var elapsed: Float = 0f

    /** True when HP has fallen into the critical low-HP warning zone (`<= 30%`). */
    val isLowHp: Boolean get() = vitals.isAlive && vitals.hpFraction <= 0.30f

    override fun onUpdate(deltaSeconds: Float) {
        elapsed += deltaSeconds.coerceAtLeast(0f)
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        // HP bar
        drawContext.setColor(trackColor)
        drawContext.fillRectangle(barX, barY, barWidth, 14f)
        val hpAlpha = if (isLowHp) 0.65f + 0.35f * ((sin(elapsed * 10.0).toFloat() + 1f) * 0.5f) else 1f
        drawContext.setColor(RgbaColor(hpHealthy.red, hpHealthy.green, hpHealthy.blue, hpAlpha))
        drawContext.fillRectangle(barX, barY, barWidth * vitals.hpFraction, 14f)

        // Shield bar
        drawContext.setColor(trackColor)
        drawContext.fillRectangle(barX, barY + 18f, barWidth * 0.82f, 8f)
        drawContext.setColor(shieldColor)
        drawContext.fillRectangle(barX, barY + 18f, barWidth * 0.82f * vitals.shieldFraction, 8f)

        // Energy bar
        drawContext.setColor(trackColor)
        drawContext.fillRectangle(barX, barY + 30f, barWidth * 0.72f, 6f)
        drawContext.setColor(energyColor)
        drawContext.fillRectangle(barX, barY + 30f, barWidth * 0.72f * vitals.energyFraction, 6f)
    }
}

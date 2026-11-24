package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/** Snapshot consumed by [BossHealthBarNode]. */
data class BossBarSnapshot(
    val visible: Boolean,
    val hpFraction: Float,
    val shieldFraction: Float,
)

/**
 * Centered overlay health bar displayed during floor boss encounters.
 */
class BossHealthBarNode(
    private val snapshotProvider: () -> BossBarSnapshot,
) : Node() {
    private val barWidth = 340f
    private val barX = (DungeonPlayfield.WIDTH - barWidth) * 0.5f
    private val barY = DungeonPlayfield.HEIGHT - 44f
    private val track = RgbaColor(0.051f, 0.067f, 0.090f, 0.88f)
    private val hpFill = RgbaColor(0.878f, 0.310f, 0.373f, 1f)
    private val shieldFill = RgbaColor(0.220f, 0.910f, 0.839f, 0.92f)
    private val frameBronze = RgbaColor(0.725f, 0.545f, 0.298f, 1f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val snap = snapshotProvider()
        if (!snap.visible) return
        drawContext.setColor(track)
        drawContext.fillRectangle(barX, barY, barWidth, 14f)
        drawContext.setColor(hpFill)
        drawContext.fillRectangle(barX, barY, barWidth * snap.hpFraction.coerceIn(0f, 1f), 14f)
        if (snap.shieldFraction > 0.001f) {
            drawContext.setColor(shieldFill)
            drawContext.fillRectangle(barX, barY - 5f, barWidth * snap.shieldFraction.coerceIn(0f, 1f), 4f)
        }
        drawContext.setColor(frameBronze)
        drawContext.strokeRectangle(barX, barY, barWidth, 14f, 2f)
    }
}

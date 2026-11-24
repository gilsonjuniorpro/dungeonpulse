package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Overlay HUD node displaying held vault keys and optional boss key emblem.
 */
class KeyCounterHudNode(
    private val readVaultKeys: () -> Int,
    private val hasBossKey: () -> Boolean = { false },
) : Node() {
    private val safe = DungeonPlayfield.hudSafeBounds()
    private val startX = safe.left + 8f
    private val startY = safe.top + 52f
    private val bronzeKey = RgbaColor(0.725f, 0.545f, 0.298f, 1f)
    private val bossCyan = RgbaColor(0.220f, 0.910f, 0.839f, 1f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val count = readVaultKeys().coerceIn(0, 6)
        drawContext.setColor(bronzeKey)
        for (i in 0 until count) {
            drawContext.fillRectangle(startX + i * 18f, startY, 12f, 12f)
        }
        if (hasBossKey()) {
            drawContext.setColor(bossCyan)
            drawContext.fillCircle(startX + count * 18f + 10f, startY + 6f, 7f)
        }
    }
}

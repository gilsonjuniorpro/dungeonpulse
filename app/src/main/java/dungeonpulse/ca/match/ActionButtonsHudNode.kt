package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Renders the right-hand combat action buttons and pause button on Pulse [Overlay].
 */
class ActionButtonsHudNode(
    private val chrome: DungeonChrome,
    private val dashReadyFraction: () -> Float = { 1f },
    private val specialReadyFraction: () -> Float = { 1f },
) : Node() {
    private val baseColor = RgbaColor(0.09f, 0.125f, 0.165f, 0.72f)
    private val attackAccent = RgbaColor(0.725f, 0.545f, 0.298f, 0.90f)
    private val dashAccent = RgbaColor(0.220f, 0.910f, 0.839f, 0.82f)
    private val specialReady = RgbaColor(0.220f, 0.910f, 0.839f, 0.95f)
    private val specialCharging = RgbaColor(0.086f, 0.369f, 0.388f, 0.70f)
    private val pauseAccent = RgbaColor(0.569f, 0.643f, 0.710f, 0.85f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawButton(drawContext, chrome.attackBox, attackAccent, 1f)
        drawButton(drawContext, chrome.dashBox, dashAccent, dashReadyFraction().coerceIn(0f, 1f))
        val sp = specialReadyFraction().coerceIn(0f, 1f)
        drawButton(drawContext, chrome.specialBox, if (sp >= 0.999f) specialReady else specialCharging, sp)
        drawButton(drawContext, chrome.pauseBox, pauseAccent, 1f)
    }

    private fun drawButton(drawContext: DrawContext, box: BoundingBox, accent: RgbaColor, fillFraction: Float) {
        drawContext.setColor(baseColor)
        drawContext.fillRectangle(box.left, box.top, box.width, box.height)
        val fillHeight = box.height * fillFraction
        if (fillHeight > 0.5f) {
            drawContext.setColor(accent)
            drawContext.fillRectangle(box.left, box.bottom - fillHeight, box.width, fillHeight)
        }
        drawContext.setColor(accent)
        drawContext.strokeRectangle(box.left, box.top, box.width, box.height, 2f)
    }
}

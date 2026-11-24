package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.TextureRegion
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Renders the right-hand combat action buttons (with weapon/dash/special/pause glyphs) on Pulse [Overlay].
 */
class ActionButtonsHudNode(
    private val chrome: DungeonChrome,
    private val dashReadyFraction: () -> Float = { 1f },
    private val specialReadyFraction: () -> Float = { 1f },
    private val art: DungeonArtSheet? = null,
) : Node() {
    private val baseColor = RgbaColor(0.075f, 0.105f, 0.145f, 0.82f)
    private val attackAccent = RgbaColor(0.725f, 0.545f, 0.298f, 0.95f)
    private val dashAccent = RgbaColor(0.220f, 0.910f, 0.839f, 0.88f)
    private val specialReady = RgbaColor(0.220f, 0.910f, 0.839f, 0.95f)
    private val specialCharging = RgbaColor(0.086f, 0.369f, 0.388f, 0.72f)
    private val pauseAccent = RgbaColor(0.569f, 0.643f, 0.710f, 0.90f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val sheet = art
        drawButton(drawContext, chrome.attackBox, attackAccent, 1f, sheet, sheet?.iconAttack)
        drawButton(drawContext, chrome.dashBox, dashAccent, dashReadyFraction().coerceIn(0f, 1f), sheet, sheet?.iconDash)
        val sp = specialReadyFraction().coerceIn(0f, 1f)
        drawButton(
            drawContext,
            chrome.specialBox,
            if (sp >= 0.999f) specialReady else specialCharging,
            sp,
            sheet,
            sheet?.iconSpecial,
        )
        drawButton(drawContext, chrome.pauseBox, pauseAccent, 1f, sheet, sheet?.iconPause)
    }

    private fun drawButton(
        drawContext: DrawContext,
        box: BoundingBox,
        accent: RgbaColor,
        fillFraction: Float,
        sheet: DungeonArtSheet?,
        icon: TextureRegion?,
    ) {
        drawContext.setColor(baseColor)
        drawContext.fillRectangle(box.left, box.top, box.width, box.height)
        val fillHeight = box.height * fillFraction
        if (fillHeight > 0.5f) {
            drawContext.setColor(RgbaColor(accent.red, accent.green, accent.blue, 0.32f))
            drawContext.fillRectangle(box.left, box.bottom - fillHeight, box.width, fillHeight)
        }
        drawContext.setColor(accent)
        drawContext.strokeRectangle(box.left, box.top, box.width, box.height, 2.5f)

        if (sheet != null && icon != null && sheet.atlas.gpu?.isReady == true) {
            val pad = box.width * 0.16f
            drawContext.setColor(RgbaColor(1f, 1f, 1f, if (fillFraction >= 0.999f) 1f else 0.55f))
            drawContext.drawAtlas(
                sheet.atlas,
                icon,
                box.left + pad,
                box.top + pad,
                box.width - pad * 2f,
                box.height - pad * 2f,
            )
        }
    }
}

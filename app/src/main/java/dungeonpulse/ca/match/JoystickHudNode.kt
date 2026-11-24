package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Overlay visual [Node] rendering the virtual movement [Joystick].
 */
class JoystickHudNode(
    private val joystick: Joystick,
    private val art: DungeonArtSheet? = null,
) : Node() {
    private val ringFill = RgbaColor(0.09f, 0.125f, 0.165f, 0.55f)
    private val ringBorder = RgbaColor(0.725f, 0.545f, 0.298f, 0.85f)
    private val knobIdle = RgbaColor(0.725f, 0.545f, 0.298f, 0.80f)
    private val knobActive = RgbaColor(0.220f, 0.910f, 0.839f, 0.95f)

    /** Current world X of the thumb knob center. */
    val knobX: Float get() = joystick.centerX + joystick.axisX * (joystick.radius * 0.58f)

    /** Current world Y of the thumb knob center. */
    val knobY: Float get() = joystick.centerY + joystick.axisY * (joystick.radius * 0.58f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val sheet = art
        if (sheet != null && sheet.atlas.gpu?.isReady == true) {
            val baseSize = joystick.radius * 2f
            drawContext.setColor(RgbaColor(1f, 1f, 1f, if (joystick.isActive) 0.95f else 0.78f))
            drawContext.drawAtlas(
                sheet.atlas,
                sheet.joystickBase,
                joystick.centerX - joystick.radius,
                joystick.centerY - joystick.radius,
                baseSize,
                baseSize,
            )
            val knobSize = joystick.radius * 0.82f
            drawContext.setColor(RgbaColor.white())
            drawContext.drawAtlas(
                sheet.atlas,
                sheet.joystickKnob,
                knobX - knobSize * 0.5f,
                knobY - knobSize * 0.5f,
                knobSize,
                knobSize,
            )
            return
        }

        drawContext.setColor(ringFill)
        drawContext.fillCircle(joystick.centerX, joystick.centerY, joystick.radius)
        drawContext.setColor(if (joystick.isActive) knobActive else knobIdle)
        drawContext.fillCircle(knobX, knobY, joystick.radius * 0.36f)
    }
}

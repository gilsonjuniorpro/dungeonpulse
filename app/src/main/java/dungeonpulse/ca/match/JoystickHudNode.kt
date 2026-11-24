package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Overlay visual [Node] rendering the virtual movement [Joystick] in overlay-local coordinates.
 */
class JoystickHudNode(
    private val joystick: Joystick,
    private val art: DungeonArtSheet? = null,
    private val localCenterX: Float = joystick.centerX,
    private val localCenterY: Float = joystick.centerY,
) : Node() {
    private val ringFill = RgbaColor(0.09f, 0.125f, 0.165f, 0.55f)
    private val knobIdle = RgbaColor(0.725f, 0.545f, 0.298f, 0.80f)
    private val knobActive = RgbaColor(0.220f, 0.910f, 0.839f, 0.95f)

    /** Current overlay-local X of the thumb knob center. */
    val knobX: Float get() = localCenterX + joystick.axisX * (joystick.radius * 0.58f)

    /** Current overlay-local Y of the thumb knob center. */
    val knobY: Float get() = localCenterY + joystick.axisY * (joystick.radius * 0.58f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val sheet = art
        if (sheet != null && sheet.atlas.gpu?.isReady == true) {
            val baseSize = joystick.radius * 2f
            drawContext.setColor(RgbaColor(1f, 1f, 1f, if (joystick.isActive) 0.98f else 0.84f))
            drawContext.drawAtlas(
                sheet.atlas,
                sheet.joystickBase,
                localCenterX - joystick.radius,
                localCenterY - joystick.radius,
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
        drawContext.fillCircle(localCenterX, localCenterY, joystick.radius)
        drawContext.setColor(if (joystick.isActive) knobActive else knobIdle)
        drawContext.fillCircle(knobX, knobY, joystick.radius * 0.36f)
    }
}

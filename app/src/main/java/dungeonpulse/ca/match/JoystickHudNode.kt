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
) : Node() {
    private val ringFill = RgbaColor(0.09f, 0.125f, 0.165f, 0.50f)
    private val knobIdle = RgbaColor(0.725f, 0.545f, 0.298f, 0.72f)
    private val knobActive = RgbaColor(0.220f, 0.910f, 0.839f, 0.90f)

    /** Current world X of the thumb knob center. */
    val knobX: Float get() = joystick.centerX + joystick.axisX * (joystick.radius * 0.58f)

    /** Current world Y of the thumb knob center. */
    val knobY: Float get() = joystick.centerY + joystick.axisY * (joystick.radius * 0.58f)

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.setColor(ringFill)
        drawContext.fillCircle(joystick.centerX, joystick.centerY, joystick.radius)
        drawContext.setColor(if (joystick.isActive) knobActive else knobIdle)
        drawContext.fillCircle(knobX, knobY, joystick.radius * 0.36f)
    }
}

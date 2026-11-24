package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoystickHudNodeTest {
    @Test
    fun knobTracksJoystickAxisAndDrawsTwoCircles() {
        val stick = Joystick(centerX = 120f, centerY = 420f, radius = 60f)
        val node = JoystickHudNode(stick)
        assertEquals(120f, node.knobX, 0.001f)

        stick.onPointer(Pointer(id = 0, x = 180f, y = 420f, kind = Pointer.Kind.Down))
        assertTrue(node.knobX > 150f)

        val draw = RecordingDrawContext()
        node.render(draw, Camera(0f, 0f, 960f, 540f))
        assertEquals(2, draw.commands.count { it.startsWith("circle(") })
    }
}

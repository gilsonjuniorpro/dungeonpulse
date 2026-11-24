package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyCounterHudNodeTest {
    @Test
    fun rendersOneBronzePipPerKeyAndCircleForBossKey() {
        var keys = 2
        var boss = true
        val hud = KeyCounterHudNode({ keys }, { boss })
        val draw = RecordingDrawContext()
        hud.render(draw, Camera(0f, 0f, 960f, 540f))
        assertEquals(2, draw.commands.count { it.startsWith("rectangle(") })
        assertEquals(1, draw.commands.count { it.startsWith("circle(") })
    }
}

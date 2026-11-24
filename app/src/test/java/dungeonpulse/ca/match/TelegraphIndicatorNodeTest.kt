package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Test

class TelegraphIndicatorNodeTest {
    @Test
    fun drawsOuterAndGrowingInnerCircleForEachActiveTelegraph() {
        val node = TelegraphIndicatorNode {
            listOf(GroundTelegraph(x = 240f, y = 180f, radius = 96f, progress = 0.6f))
        }
        val draw = RecordingDrawContext()
        node.render(draw, Camera(0f, 0f, 960f, 540f))
        assertEquals(2, draw.commands.count { it.startsWith("circle(") })
    }
}

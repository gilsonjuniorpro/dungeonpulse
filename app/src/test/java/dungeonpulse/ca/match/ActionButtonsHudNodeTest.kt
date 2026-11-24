package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionButtonsHudNodeTest {
    @Test
    fun drawsAllFourButtonsAndRespectsZeroChargeFraction() {
        val chrome = DungeonChrome(Overlay())
        val node = ActionButtonsHudNode(
            chrome = chrome,
            dashReadyFraction = { 0.5f },
            specialReadyFraction = { 0f },
        )
        val draw = RecordingDrawContext()
        node.render(draw, Camera(0f, 0f, 960f, 540f))
        assertEquals(4, draw.commands.count { it.startsWith("strokeRect(") })
        // 4 base rects + 3 non-zero charge fills (special is 0f)
        assertEquals(7, draw.commands.count { it.startsWith("rectangle(") })
    }
}

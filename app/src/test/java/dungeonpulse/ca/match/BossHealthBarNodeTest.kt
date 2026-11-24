package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BossHealthBarNodeTest {
    @Test
    fun hidesWhenNoBossActiveAndDrawsHpPlusShieldWhenActive() {
        var active = false
        val node = BossHealthBarNode { BossBarSnapshot(active, hpFraction = 0.6f, shieldFraction = 0.5f) }
        val cam = Camera(0f, 0f, 960f, 540f)

        val emptyDraw = RecordingDrawContext()
        node.render(emptyDraw, cam)
        assertEquals(0, emptyDraw.commands.count { it.startsWith("rectangle(") })

        active = true
        val liveDraw = RecordingDrawContext()
        node.render(liveDraw, cam)
        assertTrue(liveDraw.commands.count { it.startsWith("rectangle(") } == 3)
    }
}

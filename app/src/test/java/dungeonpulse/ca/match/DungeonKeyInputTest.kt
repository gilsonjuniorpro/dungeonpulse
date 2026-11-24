package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.input.Keys
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonKeyInputTest {
    @Test
    fun mapsWasdAndGamepadButtonsCleanly() {
        var lastX = 0f
        var lastY = 0f
        var dashes = 0
        var specials = 0
        var pauses = 0
        val input = DungeonKeyInput(
            object : DungeonChromeListener {
                override fun onMoveStick(axisX: Float, axisY: Float) {
                    lastX = axisX
                    lastY = axisY
                }
                override fun onDashPress() { dashes++ }
                override fun onSpecialPress() { specials++ }
                override fun onPausePress() { pauses++ }
            },
        )

        assertTrue(input.keyDown(Keys.D))
        assertTrue(input.keyDown(Keys.S))
        assertEquals(1f, lastX, 0.001f)
        assertEquals(1f, lastY, 0.001f)

        // Pressing opposite key cancels horizontal axis to 0.
        assertTrue(input.keyDown(Keys.A))
        assertEquals(0f, input.axisX, 0.001f)

        assertTrue(input.keyDown(Keys.BUTTON_B))
        assertTrue(input.keyDown(Keys.BUTTON_X))
        assertTrue(input.keyDown(Keys.ESCAPE))
        assertEquals(1, dashes)
        assertEquals(1, specials)
        assertEquals(1, pauses)
    }
}

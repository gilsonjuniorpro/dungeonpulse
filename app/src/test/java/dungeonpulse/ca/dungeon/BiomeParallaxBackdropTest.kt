package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BiomeParallaxBackdropTest {
    @Test
    fun backdropDrawsDepthLayersAndParallaxShiftsWithCamera() {
        val backdrop = BiomeParallaxBackdrop()
        val camA = Camera(0f, 0f, 960f, 540f)
        val drawA = RecordingDrawContext()
        backdrop.render(drawA, camA)

        val camB = Camera(160f, 90f, 960f, 540f)
        val drawB = RecordingDrawContext()
        backdrop.render(drawB, camB)

        assertTrue(drawA.commands.count { it.startsWith("rectangle(") } > 5)
        assertNotEquals(drawA.commands, drawB.commands)
    }
}

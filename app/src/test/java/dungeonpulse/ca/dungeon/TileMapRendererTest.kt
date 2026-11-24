package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertTrue
import org.junit.Test

class TileMapRendererTest {
    @Test
    fun drawsVisibleTilesAndSkipsOffscreenColumns() {
        val bp = RoomBlueprint.walledRoom(columns = 20, rows = 12, pillars = true)
        val renderer = TileMapRenderer(bp, tileSize = 48f)
        val smallCamera = Camera(0f, 0f, 192f, 144f)
        val draw = RecordingDrawContext()

        renderer.render(draw, smallCamera)
        val rectCount = draw.commands.count { it.startsWith("rectangle(") }
        assertTrue("Expected culled tile draws, got $rectCount", rectCount in 10..40)
    }
}

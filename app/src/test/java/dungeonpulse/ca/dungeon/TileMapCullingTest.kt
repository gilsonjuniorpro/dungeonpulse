package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertTrue
import org.junit.Test

class TileMapCullingTest {
    @Test
    fun stitchedFloorTileMapOnlyDrawsVisibleCameraWindow() {
        val graph = DungeonFloorBuilder.build(seed = 707L, roomCount = 8)
        val floor = CorridorStitcher.stitch(graph)
        val tileMap = TmxRoomAdapter.toTileMap(floor.blueprint, tileSize = 48f)

        val totalNonEmptyTiles = floor.blueprint.columns * floor.blueprint.rows
        val draw = RecordingDrawContext()
        val camera = Camera(0f, 0f, 480f, 288f)
        tileMap.render(draw, camera)

        val drawnRects = draw.commands.count { it.startsWith("rectangle(") }
        assertTrue("Culled draws ($drawnRects) must be far smaller than total grid ($totalNonEmptyTiles)", drawnRects < totalNonEmptyTiles / 2)
    }
}

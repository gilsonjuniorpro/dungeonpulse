package dungeonpulse.ca.match

import dungeonpulse.ca.dungeon.DoorController
import dungeonpulse.ca.dungeon.DungeonFloorBuilder
import dungeonpulse.ca.dungeon.MinimapModel
import dungeonpulse.ca.dungeon.RoomVisibilityMap
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertTrue
import org.junit.Test

class MinimapHudNodeTest {
    @Test
    fun rendersBackgroundPanelPlusVisibleRoomSquares() {
        val graph = DungeonFloorBuilder.build(seed = 404L, roomCount = 6)
        val fog = RoomVisibilityMap(graph)
        val doors = DoorController(graph)
        val hud = MinimapHudNode { MinimapModel.buildSnapshot(graph, fog, doors) }

        val draw = RecordingDrawContext()
        hud.render(draw, Camera(0f, 0f, 960f, 540f))
        val rects = draw.commands.count { it.startsWith("rectangle(") }
        assertTrue("Expected panel + discovered rooms, got $rects", rects >= 3)
    }
}

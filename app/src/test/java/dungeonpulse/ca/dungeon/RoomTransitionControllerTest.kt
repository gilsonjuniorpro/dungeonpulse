package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.RoomKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTransitionControllerTest {
    @Test
    fun enteringRoomUpdatesActiveIdFiresCallbackAndAdvancesMotion() {
        val graph = DungeonFloorBuilder.build(seed = 505L, roomCount = 6)
        val floor = CorridorStitcher.stitch(graph)
        val entered = mutableListOf<Int>()
        val controller = RoomTransitionController(graph, floor, onEnterRoom = { entered += it.id })

        val startId = graph.startRoom!!.id
        assertEquals(startId, controller.activeRoomId)
        val nextId = graph.neighbors(startId).first().id

        controller.enterRoom(nextId)
        assertEquals(nextId, controller.activeRoomId)
        assertEquals(0f, controller.enterMotionProgress, 0.001f)
        assertEquals(listOf(nextId), entered)

        controller.update(0.225f)
        assertTrue(controller.enterMotionProgress in 0.45f..0.55f)
        controller.update(0.5f)
        assertEquals(1f, controller.enterMotionProgress, 0.001f)

        val bounds = controller.roomWorldBounds(nextId)
        val entry = controller.entryPoint(nextId, CardinalDirection.East)
        assertTrue(bounds.contains(entry.x, entry.y))
    }
}

package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.path.AStar
import org.junit.Assert.assertTrue
import org.junit.Test

class CorridorStitcherTest {
    @Test
    fun aStarPathsFromStartCenterToBossCenterAcrossStitchedDoors() {
        val graph = DungeonFloorBuilder.build(seed = 2026L, roomCount = 7)
        val floor = CorridorStitcher.stitch(graph)
        val startCell = floor.roomCenterCell(graph.startRoom!!.id)
        val bossCell = floor.roomCenterCell(graph.bossRoom!!.id)

        val openGrid = floor.blueprint.toBooleanGrid(doorsOpen = true)
        val path = AStar(openGrid).find(startCell, bossCell)
        assertTrue("Expected A* path between Start and Boss across stitched doors", path.isNotEmpty())

        val closedGrid = floor.blueprint.toBooleanGrid(doorsOpen = false)
        val blocked = AStar(closedGrid).find(startCell, bossCell)
        assertTrue("Closed doors must block inter-room paths", blocked.isEmpty())
    }
}

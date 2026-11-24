package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.CorridorStitcher
import dungeonpulse.ca.dungeon.DungeonFloorBuilder
import dungeonpulse.ca.dungeon.RoomGraphValidator
import dungeonpulse.ca.pulse.path.AStar
import org.junit.Assert.assertTrue
import org.junit.Test

class CampaignSolvabilityTest {
    @Test
    fun allFifteenCampaignLevelsGenerateValidGraphsAndAStarBossPaths() {
        for (spec in CampaignCatalog.levels) {
            val graph = DungeonFloorBuilder.build(seed = spec.seed, roomCount = spec.roomCount)
            val validation = RoomGraphValidator.validate(graph)
            assertTrue("Level ${spec.id} invalid: ${validation.errors}", validation.isValid)

            val floor = CorridorStitcher.stitch(graph)
            val start = floor.roomCenterCell(graph.startRoom!!.id)
            val boss = floor.roomCenterCell(graph.bossRoom!!.id)
            val path = AStar(floor.blueprint.toBooleanGrid(doorsOpen = true)).find(start, boss)
            assertTrue("Level ${spec.id} must have a walkable A* path to Boss", path.isNotEmpty())
        }
    }
}

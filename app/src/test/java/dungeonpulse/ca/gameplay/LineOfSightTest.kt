package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LineOfSightTest {
    @Test
    fun pillarBlocksSightWhilePitPreservesSight() {
        val base = RoomBlueprint.walledRoom(9, 5)
        val withPillar = base.withTiles(mapOf(GridCell(4, 2) to TileKind.Pillar))
        val withPit = base.withTiles(mapOf(GridCell(4, 2) to TileKind.Pit))

        assertFalse(LineOfSight.hasClearSight(withPillar, 1.5f * 48f, 2.5f * 48f, 7.5f * 48f, 2.5f * 48f))
        assertTrue(LineOfSight.hasClearSight(withPit, 1.5f * 48f, 2.5f * 48f, 7.5f * 48f, 2.5f * 48f))
    }
}

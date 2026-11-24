package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpawnPointSelectorTest {
    @Test
    fun selectsWalkableTilesOutsideHeroSafeRadius() {
        val room = RoomBlueprint.walledRoom(15, 9, pillars = true)
        val heroX = 2.5f * 48f
        val heroY = 4.5f * 48f
        val pts = SpawnPointSelector.select(room, count = 6, heroX = heroX, heroY = heroY, seed = 42L)

        assertEquals(6, pts.size)
        for (pt in pts) {
            val col = DungeonPlayfield.worldToColumn(pt.x)
            val row = DungeonPlayfield.worldToRow(pt.y)
            assertEquals(TileKind.Floor, room.tileAt(col, row))
            assertTrue(hypot((pt.x - heroX).toDouble(), (pt.y - heroY).toDouble()) >= 134.0)
        }
    }
}

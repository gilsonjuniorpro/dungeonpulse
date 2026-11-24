package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.EnemyKind
import kotlin.math.hypot
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemySeparationTest {
    @Test
    fun stackedEnemiesSeparateCleanlyInsideRoomBounds() {
        val room = RoomBlueprint.walledRoom(11, 7)
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val a = EnemyEntity().apply { init(1, EnemyKind.Bruiser, 240f, 180f) }
        val b = EnemyEntity().apply { init(2, EnemyKind.Bruiser, 240f, 180f) }

        repeat(20) {
            EnemySeparation.resolve(listOf(a, b), collider, 1f / 60f)
        }
        val dist = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
        assertTrue("Expected enemies to push apart, got dist=$dist", dist > 18f)
    }
}

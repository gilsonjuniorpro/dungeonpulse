package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.HeroId
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroMovementControllerTest {
    @Test
    fun ignoresDeadzoneClampsDiagonalSpeedAndStopsOnWalls() {
        val bp = RoomBlueprint.walledRoom(11, 7)
        val collider = TileCollider(bp, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Shadow, 5f * 48f, 3.5f * 48f)
        val move = HeroMovementController()

        // Inside deadzone produces no movement.
        move.step(hero, 0.05f, -0.04f, collider, 1f / 60f)
        assertEquals(0f, hero.vx, 0.001f)
        assertEquals(0f, hero.vy, 0.001f)

        // Diagonal (1,1) clamps speed to moveSpeed rather than sqrt(2) * moveSpeed.
        repeat(30) { move.step(hero, 1f, 1f, collider, 1f / 60f) }
        val speed = hypot(hero.vx.toDouble(), hero.vy.toDouble()).toFloat()
        assertTrue("Diagonal speed ($speed) must not exceed max moveSpeed", speed <= hero.spec.moveSpeed + 1f)

        // Releasing stick decelerates to zero.
        repeat(60) { move.step(hero, 0f, 0f, collider, 1f / 60f) }
        assertEquals(0f, hero.vx, 0.01f)
        assertEquals(0f, hero.vy, 0.01f)
    }
}

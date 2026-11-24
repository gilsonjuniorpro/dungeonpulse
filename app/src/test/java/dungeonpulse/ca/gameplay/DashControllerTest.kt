package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashControllerTest {
    @Test
    fun dashGrantsIFramesMovesRapidlyAndClampsToWalls() {
        val bp = RoomBlueprint.walledRoom(11, 7)
        val collider = TileCollider(bp, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Vanguard, 2f * 48f, 3.5f * 48f)
        val dash = DashController()

        assertTrue(dash.tryDash(hero, 1f, 0f))
        assertTrue(dash.isDashing)
        assertTrue(hero.vitals.isInvulnerable)
        assertEquals(0, hero.vitals.takeDamage(50))
        assertFalse("Cannot double-dash during cooldown", dash.tryDash(hero, 1f, 0f))

        val startX = hero.x
        repeat(15) { dash.update(hero, collider, 1f / 60f) }
        assertTrue(hero.x > startX + 60f)
        assertFalse(dash.isDashing)
        assertFalse(collider.overlapsSolid(hero.x, hero.y, hero.radius))
    }

    @Test
    fun dashFailsWhenEnergyIsInsufficient() {
        val hero = HeroState.create(HeroId.Vanguard)
        assertTrue(hero.vitals.spendEnergy(90f))
        val dash = DashController()
        assertFalse(dash.tryDash(hero, 1f, 0f))
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HazardDashImmunityTest {
    @Test
    fun hazardDamagesOnTickAndIsIgnoredWhileDashing() {
        val bp = RoomBlueprint.walledRoom(7, 7).withTiles(mapOf(GridCell(3, 3) to TileKind.Hazard))
        val hero = HeroState.create(HeroId.Arcane, 3.5f * DungeonPlayfield.TILE_SIZE, 3.5f * DungeonPlayfield.TILE_SIZE)
        val system = HazardTileSystem(tickIntervalSeconds = 0.5f, damagePerTick = 12)

        assertEquals(0, system.update(hero, bp, isDashing = true, deltaSeconds = 0.016f))
        val firstHit = system.update(hero, bp, isDashing = false, deltaSeconds = 0.016f)
        assertTrue(firstHit > 0)
        // Still on cooldown
        assertEquals(0, system.update(hero, bp, isDashing = false, deltaSeconds = 0.1f))
        // After cooldown elapses, ticks again
        val secondHit = system.update(hero, bp, isDashing = false, deltaSeconds = 0.5f)
        assertTrue(secondHit > 0)
    }
}

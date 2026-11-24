package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Test

class HazardTileSystemTest {
    @Test
    fun ticksOnHazardTilesAndGrantsImmunityWhileDashing() {
        val room = RoomBlueprint.walledRoom(9, 7).withTiles(mapOf(GridCell(4, 3) to TileKind.Hazard))
        val hero = HeroState.create(HeroId.Vanguard, 4.5f * 48f, 3.5f * 48f)
        val system = HazardTileSystem(tickIntervalSeconds = 0.5f, damagePerTick = 10)

        assertEquals(0, system.update(hero, room, isDashing = true, deltaSeconds = 0.1f))
        assertEquals(10, system.update(hero, room, isDashing = false, deltaSeconds = 0.1f))
        assertEquals(0, system.update(hero, room, isDashing = false, deltaSeconds = 0.2f))
        assertEquals(10, system.update(hero, room, isDashing = false, deltaSeconds = 0.4f))
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShadowSpecialTest {
    @Test
    fun phantomBlinkSlashesMidpathEnemiesAndStopsAtWalls() {
        val bp = RoomBlueprint.walledRoom(11, 7)
        val collider = TileCollider(bp, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Shadow, 2f * 48f, 3.5f * 48f).apply { setAim(1f, 0f) }

        val result = ShadowSpecial.cast(hero, collider)
        assertTrue(result.endX > result.startX + 150f)
        assertTrue(result.hitsCircle(result.startX + 90f, result.startY, 14f))
        assertFalse(result.hitsCircle(result.startX + 90f, result.startY + 120f, 14f))
        assertTrue(hero.vitals.isInvulnerable)
    }
}

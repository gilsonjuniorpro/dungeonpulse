package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertTrue
import org.junit.Test

class CultistAiTest {
    @Test
    fun cultistFiresShadowBoltAtRangeAndRetreatsWhenHeroClosesIn() {
        val room = RoomBlueprint.walledRoom(13, 7)
        val grid = room.toBooleanGrid()
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val shots = ProjectilePool(8)
        val hero = HeroState.create(HeroId.Vanguard, 3.5f * 48f, 3.5f * 48f)
        val cultist = EnemyEntity().apply { init(1, EnemyKind.Cultist, 7.5f * 48f, 3.5f * 48f) }
        val ai = CultistAi()

        var fired = 0
        repeat(60) {
            if (ai.update(cultist, hero, room, grid, collider, shots, 1f / 60f) != null) fired++
        }
        assertTrue("Cultist should fire at clear range", fired >= 1)

        // Hero rushes right next to cultist -> cultist retreats eastward
        val beforeX = cultist.x
        hero.setPosition(cultist.x - 40f, cultist.y)
        repeat(45) { ai.update(cultist, hero, room, grid, collider, shots, 1f / 60f) }
        assertTrue("Cultist should kite backward when hero is too close", cultist.x > beforeX + 10f)
    }
}

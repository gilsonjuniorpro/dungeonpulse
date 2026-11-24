package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GolemAiTest {
    @Test
    fun golemTelegraphsBeforeEmittingGroundSlam() {
        val room = RoomBlueprint.walledRoom(11, 7)
        val grid = room.toBooleanGrid()
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Vanguard, 4f * 48f, 3.5f * 48f)
        val golem = EnemyEntity().apply { init(1, EnemyKind.Golem, 5f * 48f, 3.5f * 48f) }
        val ai = GolemAi()

        var sawTelegraph = false
        var slam: GolemSlamEvent? = null
        repeat(80) {
            val ev = ai.update(golem, hero, grid, collider, 1f / 60f)
            if (ai.isTelegraphing) sawTelegraph = true
            if (ev != null) slam = ev
        }
        assertTrue(sawTelegraph)
        assertNotNull(slam)
        assertTrue(slam!!.radius >= 90f)
    }
}

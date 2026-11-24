package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertTrue
import org.junit.Test

class RunnerAiTest {
    @Test
    fun runnerTriggersBurstLungeAndStrikesHero() {
        val room = RoomBlueprint.walledRoom(11, 7)
        val grid = room.toBooleanGrid()
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Shadow, 5f * 48f, 3.5f * 48f)
        val runner = EnemyEntity().apply { init(1, EnemyKind.Runner, 3f * 48f, 3.5f * 48f) }
        val ai = RunnerAi()

        var sawLunge = false
        var damage = 0
        repeat(90) {
            damage += ai.update(runner, hero, grid, collider, 1f / 60f)
            if (ai.isLunging) sawLunge = true
        }
        assertTrue("Runner should enter burst lunge", sawLunge)
        assertTrue("Runner lunge should deal contact damage", damage > 0)
    }
}

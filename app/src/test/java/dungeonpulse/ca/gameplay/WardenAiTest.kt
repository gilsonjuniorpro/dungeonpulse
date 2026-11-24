package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WardenAiTest {
    @Test
    fun wardenFlaresPointLightTelegraphAndFiresThreeBoltVolley() {
        val room = RoomBlueprint.walledRoom(13, 7)
        val grid = room.toBooleanGrid()
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val shots = ProjectilePool(16)
        val hero = HeroState.create(HeroId.Arcane, 3.5f * 48f, 3.5f * 48f)
        val warden = EnemyEntity().apply { init(1, EnemyKind.Warden, 7.5f * 48f, 3.5f * 48f) }
        val ai = WardenAi()

        var peakTelegraphRadius = 0f
        var volley: List<Projectile> = emptyList()
        repeat(75) {
            val spawned = ai.update(warden, hero, room, grid, collider, shots, 1f / 60f)
            if (ai.brain.phase == EnemyAiPhase.Windup) {
                peakTelegraphRadius = maxOf(peakTelegraphRadius, ai.telegraphLight.radius)
            }
            if (spawned.isNotEmpty()) volley = spawned
        }
        assertTrue("Telegraph light should expand during windup", peakTelegraphRadius > 90f)
        assertEquals(3, volley.size)
    }
}

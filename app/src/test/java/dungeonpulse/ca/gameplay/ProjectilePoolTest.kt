package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.model.TileKind
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectilePoolTest {
    @Test
    fun thousandFireAndExpireCyclesAllocateZeroExtraProjectiles() {
        val pool = ProjectilePool(initialCapacity = 16)
        assertEquals(16, pool.createdCount)

        repeat(1_000) { iter ->
            val shot = pool.spawn(
                owner = ProjectileOwner.Hero,
                x = 100f,
                y = 100f,
                dirX = 1f,
                dirY = 0f,
                speed = 320f,
                damage = 18,
                lifetimeSeconds = 0.05f,
            )
            shot.hitEntityIds += iter
            pool.update(0.10f)
        }

        assertEquals(0, pool.activeProjectiles.size)
        assertEquals(16, pool.createdCount)
        assertEquals(16, pool.idleCount)

        val reused = pool.spawn(ProjectileOwner.Hero, 0f, 0f, 1f, 0f, 100f, 10)
        assertTrue("hitEntityIds must reset on recycle", reused.hitEntityIds.isEmpty())
    }

    @Test
    fun projectileCrossesPitAndExpiresOnWall() {
        val base = RoomBlueprint.walledRoom(7, 5)
        val bp = base.withTiles(mapOf(GridCell(3, 2) to TileKind.Pit))
        val pool = ProjectilePool(initialCapacity = 4)

        pool.spawn(
            owner = ProjectileOwner.Hero,
            x = 2.5f * 48f,
            y = 2.5f * 48f,
            dirX = 1f,
            dirY = 0f,
            speed = 480f,
            damage = 20,
            lifetimeSeconds = 2f,
        )
        // Crosses pit at column 3
        pool.update(0.10f, bp, 48f)
        assertEquals(1, pool.activeProjectiles.size)

        // Hits east wall at column 6
        repeat(6) { pool.update(0.10f, bp, 48f) }
        assertEquals(0, pool.activeProjectiles.size)
    }
}

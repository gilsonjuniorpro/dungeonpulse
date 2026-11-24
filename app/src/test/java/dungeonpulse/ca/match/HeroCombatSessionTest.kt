package dungeonpulse.ca.match

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.gameplay.ArcaneCombat
import dungeonpulse.ca.gameplay.ArcaneSpecial
import dungeonpulse.ca.gameplay.DashController
import dungeonpulse.ca.gameplay.HeroMovementController
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.gameplay.ProjectilePool
import dungeonpulse.ca.gameplay.SpecialCooldownTracker
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroCombatSessionTest {
    @Test
    fun sixtyHzLoopDrivesHeroMoveDashPrimaryAndSpecialCleanly() {
        val room = RoomBlueprint.walledRoom(15, 9, pillars = true)
        val collider = TileCollider(room, DungeonPlayfield.TILE_SIZE)
        val hero = HeroState.create(HeroId.Arcane, startX = 2.5f * 48f, startY = 4.5f * 48f)
        val move = HeroMovementController()
        val dash = DashController()
        val weapon = ArcaneCombat()
        val specialCd = SpecialCooldownTracker(hero.spec.specialCooldownSeconds)
        val shots = ProjectilePool(32)
        val attackInput = AttackInputController()

        var stickX = 1f
        var stickY = 0f
        var boltsFired = 0

        val loop = DungeonLoop(
            onStep = { dt, _ ->
                hero.vitals.update(dt)
                weapon.update(dt)
                specialCd.update(dt)
                attackInput.update(dt)
                val dashMove = dash.update(hero, collider, dt)
                if (dashMove == null) {
                    move.step(hero, stickX, stickY, collider, dt)
                }
                if (attackInput.shouldFireAndConsumeBuffer()) {
                    if (weapon.tryAttack(hero, shots) != null) boltsFired++
                }
                shots.update(dt, room, DungeonPlayfield.TILE_SIZE)
            },
        )
        val pause = PauseController(loop)

        attackInput.onPress()
        repeat(30) { loop.update(DungeonPlayfield.FIXED_DT) }
        assertTrue("Hero should move east", hero.x > 3f * 48f)
        assertTrue("Sustained hold should fire multiple rune bolts", boltsFired >= 2)

        assertTrue(dash.tryDash(hero, 1f, 0f))
        assertTrue(specialCd.consume())
        val nova = ArcaneSpecial.cast(hero, shots)
        assertEquals(8, nova.projectiles.size)

        // Pause freezes simulation cleanly.
        val xBeforePause = hero.x
        pause.pause()
        repeat(10) { loop.update(DungeonPlayfield.FIXED_DT) }
        assertEquals(xBeforePause, hero.x, 0.001f)
    }
}

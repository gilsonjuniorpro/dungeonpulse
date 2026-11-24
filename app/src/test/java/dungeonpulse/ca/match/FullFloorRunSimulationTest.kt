package dungeonpulse.ca.match

import dungeonpulse.ca.audio.SilentAudioSink
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FullFloorRunSimulationTest {
    @Test
    fun simulatesExplorationBossDefeatAndRunResult() {
        val audio = SilentAudioSink()
        val session = PlayableVaultSession(
            config = DungeonLaunchConfig(levelId = 1, heroId = "vanguard", seed = 4040L),
            audio = audio,
        )
        session.buildStage(Overlay())

        // Enter boss room directly to validate boss encounter, combat audio, and victory scoring
        val bossRoom = session.graph.rooms.first { it.kind == RoomKind.Boss }
        val bounds = session.transitions.roomWorldBounds(bossRoom.id)
        session.hero.setPosition(bounds.centerX - 30f, bounds.centerY)
        session.transitions.enterRoom(bossRoom.id)

        assertTrue("Boss should spawn on entering Boss room", session.enemies.activeEnemies.isNotEmpty())
        assertTrue(audio.played.isNotEmpty())

        // Defeat boss deterministically and step simulation
        for (e in session.enemies.activeEnemies.toList()) {
            e.takeDamage(e.hp + e.shield + 9999)
        }
        session.step(1f / 60f)

        assertEquals(DungeonRunPhase.Victory, session.loop.phase)
        val result = session.buildRunResult(isFirstClear = true)
        assertTrue(result.victory)
        assertTrue(result.stars >= 1)
        assertTrue(result.score > 0L)
        assertTrue(result.creditsEarned > 0)
    }
}

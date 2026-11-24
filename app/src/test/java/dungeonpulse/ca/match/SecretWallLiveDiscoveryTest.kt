package dungeonpulse.ca.match

import dungeonpulse.ca.audio.DungeonSfx
import dungeonpulse.ca.audio.SilentAudioSink
import dungeonpulse.ca.gameplay.LootKind
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretWallLiveDiscoveryTest {
    @Test
    fun strikingSecretWallRevealsAlcoveSpawnsRelicAndIncrementsSecretsFound() {
        val audio = SilentAudioSink()
        val session = PlayableVaultSession(
            config = DungeonLaunchConfig(levelId = 3, heroId = "vanguard", seed = 3030L),
            audio = audio,
        )
        session.buildStage(Overlay())

        assertTrue("Level 3 should place at least 1 secret alcove", session.secretWalls.totalSecrets >= 1)
        val spot = session.secretWalls.allSpots.first()
        session.hero.setPosition(spot.x, spot.y + 12f)
        session.hero.setAim(0f, -1f)

        session.onAttackDown()
        session.step(1f / 60f)
        session.onAttackUp()

        assertEquals(1, session.secretsFound)
        assertTrue(session.secretWalls.isDiscovered(spot.id))
        assertTrue(session.lootCreditsCollected >= spot.bonusCredits || session.lootPool.activeLoot.any { it.kind == LootKind.Relic })
        assertTrue(DungeonSfx.ChestOpen in audio.played)
    }
}

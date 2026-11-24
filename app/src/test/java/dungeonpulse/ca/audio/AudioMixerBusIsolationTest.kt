package dungeonpulse.ca.audio

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.util.DungeonSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioMixerBusIsolationTest {
    @Test
    fun sfxAndMusicBusesOperateIndependentlyUnderMasterBus() {
        val mixer = Mixer()
        var sfxPlayed = 0
        val bank = DungeonAudioBank(mixer) { _, _ -> sfxPlayed++ }
        val ambient = BiomeAmbientTrack(BiomeKind.VoidVault, mixer).apply { play(loop = true) }

        bank.applySettings(DungeonSettings(masterVolume = 1f, sfxVolume = 0f, musicVolume = 0.8f))
        bank.play(DungeonSfx.AttackSlash)
        assertEquals(0, sfxPlayed)
        assertTrue(ambient.effectiveGain > 0.5f)

        bank.setMuted(true)
        assertEquals(0f, ambient.effectiveGain, 0.001f)
    }
}

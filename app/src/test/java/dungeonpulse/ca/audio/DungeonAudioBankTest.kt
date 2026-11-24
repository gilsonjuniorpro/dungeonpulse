package dungeonpulse.ca.audio

import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.util.DungeonSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonAudioBankTest {
    @Test
    fun mixerVolumesScalePlaybackAndMuteSilencesOutput() {
        val mixer = Mixer()
        val calls = ArrayList<Pair<DungeonSfx, Float>>()
        val bank = DungeonAudioBank(mixer) { cue, vol -> calls += cue to vol }
        bank.applySettings(DungeonSettings(masterVolume = 0.5f, sfxVolume = 0.8f, musicVolume = 0.6f))

        bank.play(DungeonSfx.AttackSlash, gain = 1f)
        assertEquals(1, calls.size)
        assertEquals(0.4f, calls[0].second, 0.001f)

        bank.setMuted(true)
        assertTrue(bank.isMuted)
        bank.play(DungeonSfx.BossRoar)
        assertEquals(1, calls.size)

        bank.setMuted(false)
        assertFalse(bank.isMuted)
        bank.play(DungeonSfx.RoomClear)
        assertEquals(2, calls.size)
    }
}

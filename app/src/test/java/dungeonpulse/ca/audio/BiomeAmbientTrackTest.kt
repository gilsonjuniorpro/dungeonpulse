package dungeonpulse.ca.audio

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.audio.Mixer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BiomeAmbientTrackTest {
    @Test
    fun mixerOwnsAndDisposesBiomeAmbientTrack() {
        val mixer = Mixer().apply {
            master = 0.8f
            music = 0.5f
        }
        val track = mixer.own(BiomeAmbientTrack(BiomeKind.Forge, mixer))
        track.volume = 0.5f
        track.play(loop = true)
        assertTrue(track.isPlaying)
        assertEquals(0.2f, track.effectiveGain, 0.001f)

        track.pause()
        assertFalse(track.isPlaying)
        assertEquals(0f, track.effectiveGain, 0.001f)

        mixer.dispose()
        assertTrue(track.isReleased)
    }
}

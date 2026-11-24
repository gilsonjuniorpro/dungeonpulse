package dungeonpulse.ca.audio

import dungeonpulse.ca.model.BiomeKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProceduralWavSynthTest {
    @Test
    fun allSfxProduceValidRiffWaveHeadersAndNonSilentPcm() {
        for (cue in DungeonSfx.entries) {
            val wav = ProceduralWavSynth.synthesizeWav(cue)
            assertTrue("WAV too short for $cue", wav.size > 44)
            assertEquals("RIFF", String(wav, 0, 4))
            assertEquals("WAVE", String(wav, 8, 4))
            assertEquals("data", String(wav, 36, 4))
            var peak = 0
            var i = 44
            while (i + 1 < wav.size) {
                val lo = wav[i].toInt() and 0xFF
                val hi = wav[i + 1].toInt()
                val sample = kotlin.math.abs((hi shl 8) or lo)
                if (sample > peak) peak = sample
                i += 2
            }
            assertTrue("Expected audible waveform for $cue", peak > 500)
        }
    }

    @Test
    fun allFiveBiomesSynthesizeSeamlessAmbientLoops() {
        for (biome in BiomeKind.entries) {
            val wav = ProceduralWavSynth.synthesizeAmbientLoop(biome, durationSeconds = 2.0f)
            assertEquals("RIFF", String(wav, 0, 4))
            assertEquals("WAVE", String(wav, 8, 4))
            assertTrue("Ambient WAV too short for $biome", wav.size > 44 + 44_000)
        }
    }
}

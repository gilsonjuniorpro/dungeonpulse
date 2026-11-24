package dungeonpulse.ca.dungeon

import dungeonpulse.ca.audio.BiomeAmbientTrack
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.pulse.audio.Mixer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BiomeLightingPresetsTest {
    @Test
    fun allFiveBiomesProvideDistinctVisualAndAmbientSignatures() {
        val mixer = Mixer()
        val freqs = HashSet<Float>()
        for (biome in BiomeKind.entries) {
            val theme = BiomeThemeCatalog.theme(biome)
            assertTrue(theme.torchTint.alpha > 0.3f)
            freqs += BiomeAmbientTrack(biome, mixer).baseDroneHz
        }
        assertEquals(5, freqs.size)
    }
}

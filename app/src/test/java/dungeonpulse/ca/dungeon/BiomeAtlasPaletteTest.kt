package dungeonpulse.ca.dungeon

import dungeonpulse.ca.gameplay.DailyMutator
import dungeonpulse.ca.model.BiomeKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BiomeAtlasPaletteTest {
    @Test
    fun resolvesDistinctBiomesAndDarkCryptMutatorShrinksTorches() {
        val crypt = BiomeAtlasPalette.forLevel(1)
        val voidVault = BiomeAtlasPalette.forLevel(15)
        val darkCrypt = BiomeAtlasPalette.forLevel(1, DailyMutator.DarkCrypt)

        assertEquals(BiomeKind.Crypt, crypt.biome)
        assertEquals(BiomeKind.VoidVault, voidVault.biome)
        assertTrue(darkCrypt.torchRadius < crypt.torchRadius)
    }
}

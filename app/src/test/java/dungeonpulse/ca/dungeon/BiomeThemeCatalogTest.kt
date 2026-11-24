package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.BiomeKind
import org.junit.Assert.assertEquals
import org.junit.Test

class BiomeThemeCatalogTest {
    @Test
    fun allFiveBiomesProvideUniqueLightingTints() {
        val tints = BiomeKind.entries.map { BiomeThemeCatalog.theme(it).torchTint }.toSet()
        assertEquals(5, tints.size)
    }
}

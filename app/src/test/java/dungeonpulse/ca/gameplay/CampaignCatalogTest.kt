package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.BiomeKind
import org.junit.Assert.assertEquals
import org.junit.Test

class CampaignCatalogTest {
    @Test
    fun definesFifteenLevelsWithThreeLevelsPerBiome() {
        assertEquals(15, CampaignCatalog.levels.size)
        for (biome in BiomeKind.entries) {
            assertEquals(3, CampaignCatalog.levelsForBiome(biome).size)
        }
        assertEquals(BiomeKind.Crypt, CampaignCatalog.level(1).biome)
        assertEquals(BiomeKind.VoidVault, CampaignCatalog.level(15).biome)
    }
}

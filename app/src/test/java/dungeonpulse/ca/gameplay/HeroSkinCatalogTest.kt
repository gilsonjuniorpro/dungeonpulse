package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroSkinCatalogTest {
    @Test
    fun eachHeroHasThreeUniqueSkinsWithOneDefault() {
        assertEquals(9, HeroSkinCatalog.all.map { it.id }.toSet().size)
        for (hero in HeroId.entries) {
            val skins = HeroSkinCatalog.forHero(hero)
            assertEquals(3, skins.size)
            assertTrue(HeroSkinCatalog.defaultSkin(hero).isDefault)
        }
    }
}

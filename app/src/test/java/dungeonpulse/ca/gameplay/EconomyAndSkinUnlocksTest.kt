package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyAndSkinUnlocksTest {
    @Test
    fun verifiesAllNineSkinsAndPurchaseGuards() {
        assertEquals(9, HeroSkinCatalog.all.size)
        for (hero in HeroId.entries) {
            assertEquals(3, HeroSkinCatalog.forHero(hero).size)
        }
        val starSkin = HeroSkinCatalog.byId("vanguard_astral")!!
        assertTrue(EconomyManager.buySkin(9999, totalStars = 10, starSkin, alreadyOwned = false) is PurchaseOutcome.LockedByStars)
        assertTrue(EconomyManager.buySkin(0, totalStars = 20, starSkin, alreadyOwned = false) is PurchaseOutcome.Success)
        assertTrue(EconomyManager.buyUpgrade(9999, UpgradeKind.Power, currentRank = UpgradeCatalog.MAX_RANK) is PurchaseOutcome.AlreadyMaxedOrOwned)
    }
}

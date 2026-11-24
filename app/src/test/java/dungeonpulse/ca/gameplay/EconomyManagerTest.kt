package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyManagerTest {
    @Test
    fun upgradePurchaseDeductsCreditsAndBlocksWhenInsufficientOrMaxed() {
        val ok = EconomyManager.buyUpgrade(100, UpgradeKind.Vitality, currentRank = 0)
        assertTrue(ok is PurchaseOutcome.Success)
        assertEquals(40, (ok as PurchaseOutcome.Success).remainingCredits)
        assertEquals(1, ok.newRank)

        val broke = EconomyManager.buyUpgrade(20, UpgradeKind.Power, currentRank = 0)
        assertTrue(broke is PurchaseOutcome.InsufficientCredits)

        val maxed = EconomyManager.buyUpgrade(9999, UpgradeKind.Shield, currentRank = UpgradeCatalog.MAX_RANK)
        assertEquals(PurchaseOutcome.AlreadyMaxedOrOwned, maxed)
    }
}

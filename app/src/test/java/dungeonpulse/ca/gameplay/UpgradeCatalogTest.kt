package dungeonpulse.ca.gameplay

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpgradeCatalogTest {
    @Test
    fun upgradeCostsEscalateUntilMaxRank() {
        for (kind in UpgradeKind.entries) {
            var prev = 0
            for (rank in 0 until UpgradeCatalog.MAX_RANK) {
                val cost = UpgradeCatalog.nextCost(kind, rank)!!
                assertTrue(cost > prev)
                prev = cost
            }
            assertNull(UpgradeCatalog.nextCost(kind, UpgradeCatalog.MAX_RANK))
        }
    }
}

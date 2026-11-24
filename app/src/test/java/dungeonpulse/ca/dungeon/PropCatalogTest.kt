package dungeonpulse.ca.dungeon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PropCatalogTest {
    @Test
    fun destructiblePropsHavePositiveHpAndNonDestructibleDecorativePropsDoNotBlock() {
        for (spec in PropCatalog.destructibles()) {
            assertTrue("${spec.kind} must have positive HP", spec.maxHp > 0)
            assertTrue("${spec.kind} should roll credit drops", spec.creditDropChance > 0f)
        }
        assertFalse(PropCatalog.spec(PropKind.FloorCrack).isSolid)
        assertTrue(PropCatalog.spec(PropKind.Brazier).emitsLight)
    }
}

package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Test

class AchievementCatalogTest {
    @Test
    fun catalogDefinesAllFifteenUniqueAchievements() {
        assertEquals(15, AchievementCatalog.all.size)
        assertEquals(15, AchievementId.entries.size)
    }
}

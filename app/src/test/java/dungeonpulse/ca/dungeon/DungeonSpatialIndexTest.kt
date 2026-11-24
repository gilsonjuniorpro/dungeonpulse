package dungeonpulse.ca.dungeon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonSpatialIndexTest {
    @Test
    fun radiusQueryFindsNearbyEntitiesAndExcludesDistantOnes() {
        val index = DungeonSpatialIndex(cellSize = 64f)
        index.upsert(1, cx = 100f, cy = 100f, halfWidth = 16f)
        index.upsert(2, cx = 140f, cy = 100f, halfWidth = 16f)
        index.upsert(3, cx = 500f, cy = 500f, halfWidth = 16f)

        val hits = index.queryRadius(100f, 100f, radius = 60f)
        assertEquals(setOf(1, 2), hits.toSet())

        index.remove(2)
        assertEquals(listOf(1), index.queryRadius(100f, 100f, radius = 60f))
        assertTrue(index.size == 2)
    }
}

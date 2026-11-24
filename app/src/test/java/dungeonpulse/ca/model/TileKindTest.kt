package dungeonpulse.ca.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TileKindTest {
    @Test
    fun gidRoundTripsEveryTileKind() {
        for (kind in TileKind.entries) {
            assertEquals(kind, TileKind.fromGid(kind.gid))
        }
        assertEquals(TileKind.Empty, TileKind.fromGid(-5))
        assertEquals(TileKind.Floor, TileKind.fromGid(99))
    }

    @Test
    fun doorWalkabilityDependsOnOpenState() {
        assertTrue(TileKind.Door.isWalkable(doorsOpen = true))
        assertFalse(TileKind.Door.isWalkable(doorsOpen = false))
        assertTrue(TileKind.Door.isSolid(doorsOpen = false))
    }

    @Test
    fun pitsBlockWalkingButAllowProjectilesOverGap() {
        assertFalse(TileKind.Pit.isWalkable())
        assertFalse(TileKind.Pit.blocksProjectiles)
        assertTrue(TileKind.Wall.blocksProjectiles)
        assertTrue(TileKind.Pillar.blocksProjectiles)
    }
}

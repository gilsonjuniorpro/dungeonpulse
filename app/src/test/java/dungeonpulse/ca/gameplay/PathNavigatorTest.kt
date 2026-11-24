package dungeonpulse.ca.gameplay

import dungeonpulse.ca.pulse.path.BooleanGrid
import dungeonpulse.ca.pulse.path.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PathNavigatorTest {
    @Test
    fun navigatesAroundPartialBarrierAndReturnsEmptyWhenFullyBlocked() {
        val barrier = setOf(GridCell(3, 0), GridCell(3, 1), GridCell(3, 2))
        val openDetour = BooleanGrid.open(columns = 7, rows = 4, blocked = barrier)
        val nav = PathNavigator(tileSize = 48f)

        val waypoints = nav.planNow(openDetour, 24f, 24f, 6 * 48f + 24f, 24f)
        assertTrue("Expected detour through row 3", waypoints.size >= 8)
        assertTrue(nav.hasPath)

        val (dx, dy) = nav.nextDirection(openDetour, 24f, 24f, 6 * 48f + 24f, 24f, 0.016f)
        assertTrue("Direction vector must be non-zero", dx != 0f || dy != 0f)

        val sealed = BooleanGrid.open(columns = 7, rows = 4, blocked = barrier + GridCell(3, 3))
        val blockedPath = nav.planNow(sealed, 24f, 24f, 6 * 48f + 24f, 24f)
        assertTrue(blockedPath.isEmpty())
        assertFalse(nav.hasPath)
        assertEquals(0f to 0f, nav.nextDirection(sealed, 24f, 24f, 6 * 48f + 24f, 24f, 0.016f))
    }
}

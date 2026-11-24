package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialCooldownTrackerTest {
    @Test
    fun tracksCooldownProgressAndAppliesKillRefunds() {
        val tracker = SpecialCooldownTracker(cooldownSeconds = 6f, killRefundSeconds = 1f)
        assertTrue(tracker.isReady)
        assertEquals(1f, tracker.readyFraction, 0.001f)

        assertTrue(tracker.consume())
        assertFalse(tracker.isReady)
        assertFalse(tracker.consume())

        tracker.update(3f)
        assertEquals(0.5f, tracker.readyFraction, 0.001f)

        tracker.onEnemyKilled(multiplier = 3f)
        assertTrue(tracker.isReady)
        assertEquals(1f, tracker.readyFraction, 0.001f)
    }
}

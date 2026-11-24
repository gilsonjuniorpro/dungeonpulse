package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SecretWallTrackerTest {
    @Test
    fun strikingNearCrackedWallRevealsSecretOnce() {
        val tracker = SecretWallTracker(listOf(SecretWallSpot(1, 300f, 120f, bonusCredits = 50)))
        assertNull(tracker.probeStrike(100f, 100f, 40f))
        val found = tracker.probeStrike(280f, 120f, 45f)
        assertNotNull(found)
        assertEquals(1, tracker.discoveredCount)
        assertNull(tracker.probeStrike(280f, 120f, 45f))
    }
}

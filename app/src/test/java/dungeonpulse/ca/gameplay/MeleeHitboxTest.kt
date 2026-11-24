package dungeonpulse.ca.gameplay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeleeHitboxTest {
    @Test
    fun hitsFrontTargetsMissesBehindAndHandlesWrapAround() {
        val slash = MeleeHitbox(
            originX = 100f,
            originY = 100f,
            angleDegrees = 175f,
            radius = 70f,
            sweepDegrees = 100f,
        )
        // Directly across the -180/180 seam (at -170 deg) -> inside sweep.
        assertTrue(slash.overlapsCircle(targetX = 50f, targetY = 92f, targetRadius = 12f))
        // Directly behind hero (+X) -> outside sweep.
        assertFalse(slash.overlapsCircle(targetX = 150f, targetY = 100f, targetRadius = 12f))
        // In front but beyond reach -> outside radius.
        assertFalse(slash.overlapsCircle(targetX = 5f, targetY = 100f, targetRadius = 12f))
    }

    @Test
    fun full360ShockwaveHitsEveryDirectionWithinRadius() {
        val nova = MeleeHitbox(0f, 0f, angleDegrees = 0f, radius = 96f, sweepDegrees = 360f)
        assertTrue(nova.overlapsCircle(-80f, 0f, 12f))
        assertTrue(nova.overlapsCircle(0f, -80f, 12f))
        assertFalse(nova.overlapsCircle(140f, 0f, 12f))
    }
}

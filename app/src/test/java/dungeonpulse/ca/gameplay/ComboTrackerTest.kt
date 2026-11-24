package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Test

class ComboTrackerTest {
    @Test
    fun escalatesMultiplierCapsAtMaxAndResetsAfterDecay() {
        val combo = ComboTracker(windowSeconds = 3f, maxMultiplier = 4f)
        assertEquals(1f, combo.multiplier, 0.001f)

        repeat(5) { combo.registerKill() }
        assertEquals(5, combo.count)
        assertEquals(2.0f, combo.multiplier, 0.001f)

        repeat(20) { combo.registerKill() }
        assertEquals(4.0f, combo.multiplier, 0.001f)
        assertEquals(25, combo.peakCount)

        combo.update(3.1f)
        assertEquals(0, combo.count)
        assertEquals(1f, combo.multiplier, 0.001f)
        assertEquals(25, combo.peakCount)
    }
}

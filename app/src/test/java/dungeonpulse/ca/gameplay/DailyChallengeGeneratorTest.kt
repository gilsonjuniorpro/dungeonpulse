package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DailyChallengeGeneratorTest {
    @Test
    fun sameDateIsDeterministicAndDifferentDatesVary() {
        val a = DailyChallengeGenerator.forDate("2026-11-24")
        val b = DailyChallengeGenerator.forDate("2026-11-24")
        val next = DailyChallengeGenerator.forDate("2026-11-25")
        assertEquals(a, b)
        assertNotEquals(a.seed, next.seed)
    }
}

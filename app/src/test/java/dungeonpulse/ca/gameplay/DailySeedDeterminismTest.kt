package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySeedDeterminismTest {
    @Test
    fun thirtyDaysRotateMutatorsDeterministically() {
        val mutatorsSeen = HashSet<DailyMutator>()
        val seedsSeen = HashSet<Long>()
        for (day in 1..30) {
            val key = "2026-11-%02d".format(day)
            val a = DailyChallengeGenerator.forDate(key)
            val b = DailyChallengeGenerator.forDate(key)
            assertEquals(a, b)
            mutatorsSeen += a.mutator
            seedsSeen += a.seed
            assertTrue(a.roomCount in 7..10)
        }
        assertEquals(30, seedsSeen.size)
        assertTrue(mutatorsSeen.size >= 3)
    }
}

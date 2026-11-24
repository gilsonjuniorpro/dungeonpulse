package dungeonpulse.ca.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonSeedTest {
    @Test
    fun identicalSeedsProduceIdenticalSequences() {
        val a = DungeonSeed(4242L)
        val b = DungeonSeed(4242L)
        repeat(50) {
            assertEquals(a.nextLong(), b.nextLong())
        }
    }

    @Test
    fun nextIntAndFloatRespectBounds() {
        val rng = DungeonSeed(777L)
        repeat(200) {
            val i = rng.nextInt(3, 9)
            assertTrue(i in 3..9)
            val f = rng.nextFloat()
            assertTrue(f >= 0f && f < 1f)
        }
        assertFalse(rng.chance(0f))
        assertTrue(rng.chance(1f))
    }

    @Test
    fun forksDivergeDeterministically() {
        val root = DungeonSeed(99L)
        val roomRng = root.fork(1L)
        val lootRng = root.fork(2L)
        assertNotEquals(roomRng.nextLong(), lootRng.nextLong())
        assertEquals("b", DungeonSeed(5L).pick(listOf("a", "b", "c")))
    }
}

package dungeonpulse.ca.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonLoopTest {
    @Test
    fun ticksOnlyWhileRunningAndFreezesWhenPaused() {
        var stepped = 0
        val loop = DungeonLoop(onStep = { _, _ -> stepped++ })
        loop.update(DungeonPlayfield.FIXED_DT)
        loop.update(DungeonPlayfield.FIXED_DT)
        assertEquals(2L, loop.tickCount)
        assertEquals(2, stepped)

        loop.setPaused(true)
        assertTrue(loop.isPaused)
        loop.update(DungeonPlayfield.FIXED_DT)
        assertEquals(2L, loop.tickCount)

        loop.setPaused(false)
        assertFalse(loop.isPaused)
        loop.update(DungeonPlayfield.FIXED_DT)
        assertEquals(3L, loop.tickCount)
    }

    @Test
    fun finishIsTerminalAndIgnoresLaterPauseOrFlip() {
        val phases = mutableListOf<DungeonRunPhase>()
        val loop = DungeonLoop(onPhaseChanged = { phases += it })
        loop.finish(victory = true)
        loop.finish(victory = false)
        loop.setPaused(true)
        loop.update(DungeonPlayfield.FIXED_DT)

        assertEquals(DungeonRunPhase.Victory, loop.phase)
        assertTrue(loop.isFinished)
        assertEquals(0L, loop.tickCount)
        assertEquals(listOf(DungeonRunPhase.Victory), phases)
    }
}

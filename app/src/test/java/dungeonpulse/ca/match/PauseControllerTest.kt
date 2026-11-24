package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PauseControllerTest {
    @Test
    fun pauseAndResumePreserveHeroVitalsAndSimulationClock() {
        val hero = HeroState.create(HeroId.Arcane)
        hero.vitals.takeDamage(20, grantIFrames = false)
        val hpBefore = hero.vitals.hp
        val shieldBefore = hero.vitals.shield

        val loop = DungeonLoop()
        val events = mutableListOf<Boolean>()
        val pause = PauseController(loop) { events += it }

        loop.update(DungeonPlayfield.FIXED_DT)
        assertTrue(pause.toggle())
        loop.update(DungeonPlayfield.FIXED_DT)
        assertEquals(1L, loop.tickCount)

        pause.resume()
        assertFalse(pause.isPaused)
        assertEquals(hpBefore, hero.vitals.hp)
        assertEquals(shieldBefore, hero.vitals.shield)
        assertEquals(listOf(true, false), events)
    }
}

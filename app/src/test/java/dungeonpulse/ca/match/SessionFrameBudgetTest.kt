package dungeonpulse.ca.match

import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionFrameBudgetTest {
    @Test
    fun sixHundredCombatTicksStayWellUnderSixteenMillisPerFrame() {
        val session = PlayableVaultSession(DungeonLaunchConfig(levelId = 10, heroId = "shadow", seed = 5150L))
        session.buildStage(Overlay())
        val combatRoom = session.graph.rooms.first { it.kind == RoomKind.Combat }
        session.transitions.enterRoom(combatRoom.id)

        // Warmup JIT
        repeat(30) { session.step(1f / 60f) }

        val startNs = System.nanoTime()
        session.onAttackDown()
        repeat(600) { idx ->
            session.onMoveStick(if (idx % 60 < 30) 0.7f else -0.7f, 0.25f)
            session.step(1f / 60f)
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
        val avgMs = elapsedMs / 600.0
        assertTrue("Average frame step ${avgMs}ms exceeded 8ms budget", avgMs < 8.0)
    }
}

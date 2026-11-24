package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyAiStateTest {
    @Test
    fun advancesWindupToAttackAndRecoveryCleanly() {
        val enemy = EnemyEntity().apply { init(1, EnemyKind.Bruiser, 100f, 100f) }
        val brain = EnemyAiBrain()

        assertTrue(brain.startWindup(enemy))
        assertEquals(EnemyAiPhase.Windup, brain.phase)

        assertFalse(brain.tickTimers(enemy, 0.14f))
        assertTrue(brain.windupProgress in 0.4f..0.6f)

        assertTrue(brain.tickTimers(enemy, 0.20f))
        assertEquals(EnemyAiPhase.Attack, brain.phase)

        brain.tickTimers(enemy, 0.016f)
        assertEquals(EnemyAiPhase.Recover, brain.phase)

        brain.tickTimers(enemy, 0.30f)
        assertEquals(EnemyAiPhase.Chase, brain.phase)
    }
}

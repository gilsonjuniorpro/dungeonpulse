package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BossPhaseControllerTest {
    @Test
    fun entersPhaseTwoOnceAtHalfHpAndAcceleratesCooldown() {
        var transitions = 0
        val ctrl = BossPhaseController(BossCatalog.spec(BossId.CryptLord)) { transitions++ }

        assertEquals(BossPhase.Phase1, ctrl.phase)
        ctrl.update(hpFraction = 0.80f, deltaSeconds = 0.90f)
        assertEquals(BossPhase.Phase1, ctrl.phase)
        assertEquals(1, ctrl.patternCycleIndex)

        ctrl.update(hpFraction = 0.45f, deltaSeconds = 0.10f)
        ctrl.update(hpFraction = 0.30f, deltaSeconds = 0.40f)
        assertEquals(BossPhase.Phase2, ctrl.phase)
        assertEquals(1, transitions)
        assertTrue(ctrl.patternCycleIndex >= 2)
    }
}

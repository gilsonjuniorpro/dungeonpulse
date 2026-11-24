package dungeonpulse.ca.gameplay

import org.junit.Assert.assertTrue
import org.junit.Test

class DailyMutatorTest {
    @Test
    fun mutatorsApplyDistinctRiskRewardTradeoffs() {
        assertTrue(DailyMutator.GlassCannon.heroDamageMultiplier > 1.5f)
        assertTrue(DailyMutator.GlassCannon.heroHpMultiplier < 0.7f)
        assertTrue(DailyMutator.DoubleLoot.lootMultiplier == 2.0f)
        assertTrue(DailyMutator.DarkCrypt.lightRadiusMultiplier < 0.7f)
    }
}

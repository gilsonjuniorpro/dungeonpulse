package dungeonpulse.ca.gameplay

import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreAndCreditsTest {
    @Test
    fun flawlessVictoryScoresHigherAndFirstClearGrantsBonusCredits() {
        val spec = CampaignCatalog.level(3)
        val flawless = ScoreCalculator.calculate(spec, true, 7, 20, 8, 70f, 0, 1)
        val bruised = ScoreCalculator.calculate(spec, true, 7, 20, 8, 70f, 35, 1)
        assertTrue(flawless > bruised)

        val firstClear = CreditRewardCalculator.calculate(spec, true, 3, 25, isFirstClear = true)
        val repeatClear = CreditRewardCalculator.calculate(spec, true, 3, 25, isFirstClear = false)
        assertTrue(firstClear > repeatClear)
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.DifficultyMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StarAndScoreInvariantsTest {
    @Test
    fun starRatingScoreAndCreditsObeyInvariants() {
        val level = CampaignCatalog.level(7)
        assertEquals(0, StarRatingCalculator.calculate(level, victory = false, 40f, 0, 7, 7, 1))
        assertEquals(3, StarRatingCalculator.calculate(level, victory = true, 40f, 0, 7, 7, 1))

        val normalScore = ScoreCalculator.calculate(level, true, 7, 20, 6, 80f, 20, 0)
        val flawlessScore = ScoreCalculator.calculate(level, true, 7, 20, 6, 80f, 0, 1)
        assertTrue(flawlessScore > normalScore)

        val normalCr = CreditRewardCalculator.calculate(level, true, 3, 50, true, DifficultyMode.Normal.creditMultiplier)
        val insaneCr = CreditRewardCalculator.calculate(level, true, 3, 50, true, DifficultyMode.Insane.creditMultiplier)
        assertTrue(insaneCr >= normalCr * 2 - 2)
    }
}

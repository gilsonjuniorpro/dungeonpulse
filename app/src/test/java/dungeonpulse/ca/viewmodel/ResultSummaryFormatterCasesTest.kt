package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.repository.AwardSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultSummaryFormatterCasesTest {
    @Test
    fun formatsVictoryAndDefeatCardsCleanly() {
        val win = RunResult(2, HeroId.Shadow, true, 85f, 7, 7, 22, 12, 8, 1, 3100L, 180, 3)
        val award = AwardSummary(unlockedNextLevelId = 3, unlockedHardInsane = false, newAchievements = listOf(AchievementId.FirstVaultClear), totalCreditsAwarded = 260)
        val winCard = ResultSummaryFormatter.format(win, award)
        assertTrue(winCard.victory)
        assertEquals("★★★", winCard.starGlyphs)
        assertEquals(3, winCard.unlockedNextLevelId)
        assertEquals(1, winCard.unlockedAchievementTitles.size)

        val loss = win.copy(victory = false, stars = 0)
        val lossAward = AwardSummary(null, false, emptyList(), 30)
        val lossCard = ResultSummaryFormatter.format(loss, lossAward)
        assertFalse(lossCard.victory)
        assertEquals("☆☆☆", lossCard.starGlyphs)
    }
}

package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.repository.AwardSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class ResultSummaryFormatterTest {
    @Test
    fun formatsTimeStarGlyphsAndAchievementNames() {
        val run = RunResult(2, HeroId.Vanguard, true, 125f, 7, 7, 25, 10, 9, 1, 4100L, 140, 3)
        val award = AwardSummary(3, false, listOf(AchievementId.FirstVaultClear), 190)
        val card = ResultSummaryFormatter.format(run, award)
        assertEquals("★★★", card.starGlyphs)
        assertEquals("02:05", card.formattedTime)
        assertEquals(listOf("First Descent"), card.unlockedAchievementTitles)
    }
}

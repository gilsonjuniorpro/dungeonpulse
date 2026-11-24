package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementFullMatrixTest {
    @Test
    fun evaluatesAllCoreMilestonesAndSkipsAlreadyUnlocked() {
        assertEquals(15, AchievementCatalog.all.size)
        val result = RunResult(
            levelId = 15,
            heroId = HeroId.Arcane,
            victory = true,
            elapsedSeconds = 60f,
            clearedRooms = 9,
            totalRooms = 9,
            enemiesDefeated = 35,
            damageTaken = 0,
            peakCombo = 12,
            secretsFound = 2,
            score = 8400L,
            creditsEarned = 520,
            stars = 3,
            isDailyChallenge = true,
            difficultyId = "insane",
        )
        val earned = AchievementEvaluator.evaluate(result, totalStars = 45, totalUpgradeRanks = 15, alreadyUnlocked = emptySet())
        assertTrue(AchievementId.FirstVaultClear in earned)
        assertTrue(AchievementId.FlawlessVault in earned)
        assertTrue(AchievementId.VoidConqueror in earned)
        assertTrue(AchievementId.InsaneSurvivor in earned)
        assertTrue(AchievementId.DailyChallenger in earned)
        assertTrue(AchievementId.Stars45 in earned)

        val repeatEarned = AchievementEvaluator.evaluate(result, totalStars = 45, totalUpgradeRanks = 15, alreadyUnlocked = earned.toSet())
        assertTrue(repeatEarned.isEmpty())
    }
}

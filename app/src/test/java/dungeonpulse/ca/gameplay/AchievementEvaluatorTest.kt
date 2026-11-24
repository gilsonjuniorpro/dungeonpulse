package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementEvaluatorTest {
    @Test
    fun evaluatesNewMilestonesWithoutReAwardingUnlockedOnes() {
        val run = RunResult(
            levelId = 15,
            heroId = HeroId.Arcane,
            victory = true,
            elapsedSeconds = 90f,
            clearedRooms = 9,
            totalRooms = 9,
            enemiesDefeated = 35,
            damageTaken = 0,
            peakCombo = 12,
            secretsFound = 1,
            score = 9200L,
            creditsEarned = 420,
            stars = 3,
            isDailyChallenge = true,
            difficultyId = "insane",
        )
        val newly = AchievementEvaluator.evaluate(
            result = run,
            totalStars = 45,
            totalUpgradeRanks = 6,
            alreadyUnlocked = setOf(AchievementId.FirstVaultClear),
        )
        assertFalse(AchievementId.FirstVaultClear in newly)
        assertTrue(AchievementId.VoidConqueror in newly)
        assertTrue(AchievementId.FlawlessVault in newly)
        assertTrue(AchievementId.InsaneSurvivor in newly)
        assertTrue(AchievementId.Stars45 in newly)
        assertTrue(AchievementId.DailyChallenger in newly)
    }
}

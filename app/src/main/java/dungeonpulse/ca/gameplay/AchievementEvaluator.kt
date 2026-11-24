package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.RunResult

/** Pure evaluator determining newly unlocked achievements after a run or Armory purchase. */
object AchievementEvaluator {
    fun evaluate(
        result: RunResult?,
        totalStars: Int,
        totalUpgradeRanks: Int,
        alreadyUnlocked: Set<AchievementId>,
    ): List<AchievementId> {
        val earned = LinkedHashSet<AchievementId>()

        if (result != null && result.victory) {
            earned += AchievementId.FirstVaultClear
            if (result.levelId >= 3) earned += AchievementId.CryptSlayer
            if (result.levelId >= 6) earned += AchievementId.FungalSlayer
            if (result.levelId >= 9) earned += AchievementId.ForgeSlayer
            if (result.levelId >= 12) earned += AchievementId.FrostSlayer
            if (result.levelId >= 15) earned += AchievementId.VoidConqueror
            if (result.isFlawless) earned += AchievementId.FlawlessVault
            if (result.isDailyChallenge) earned += AchievementId.DailyChallenger
            if (DifficultyMode.fromWireId(result.difficultyId) == DifficultyMode.Insane) {
                earned += AchievementId.InsaneSurvivor
            }
        }
        if (result != null) {
            if (result.peakCombo >= 10) earned += AchievementId.ComboMaster
            if (result.secretsFound >= 1) earned += AchievementId.SecretSeeker
        }
        if (totalStars >= 15) earned += AchievementId.Stars15
        if (totalStars >= 30) earned += AchievementId.Stars30
        if (totalStars >= 45) earned += AchievementId.Stars45
        if (totalUpgradeRanks >= 5) earned += AchievementId.ArmoryPatron

        return earned.filter { it !in alreadyUnlocked }
    }
}

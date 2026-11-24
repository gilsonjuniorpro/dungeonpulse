package dungeonpulse.ca.repository

import dungeonpulse.ca.gameplay.AchievementEvaluator
import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import dungeonpulse.ca.repository.entity.LevelProgressEntity
import dungeonpulse.ca.repository.entity.RunRecordEntity

/** Outcome returned after persisting a completed run. */
data class AwardSummary(
    val unlockedNextLevelId: Int?,
    val unlockedHardInsane: Boolean,
    val newAchievements: List<AchievementId>,
    val totalCreditsAwarded: Int,
)

/** Applies a [RunResult] cleanly to [DungeonRepository] while preventing star/score regression. */
class ProgressAwardService(
    private val repository: DungeonRepository,
) {
    suspend fun applyRun(
        result: RunResult,
        dailyDateKey: String? = null,
        nowMs: Long = System.currentTimeMillis(),
    ): AwardSummary {
        val profile = repository.ensureSeeded()
        var nextUnlocked: Int? = null
        var unlockedHardInsane = false

        if (!result.isDailyChallenge) {
            val current = repository.getLevel(result.levelId)
                ?: LevelProgressEntity(levelId = result.levelId, unlocked = true)
            val bestTime = when {
                !result.victory -> current.bestTimeSeconds
                current.bestTimeSeconds <= 0f -> result.elapsedSeconds
                else -> minOf(current.bestTimeSeconds, result.elapsedSeconds)
            }
            repository.upsertLevel(
                current.copy(
                    unlocked = true,
                    cleared = current.cleared || result.victory,
                    bestStars = maxOf(current.bestStars, result.stars),
                    bestScore = maxOf(current.bestScore, result.score),
                    bestTimeSeconds = bestTime,
                ),
            )
            if (result.victory && result.levelId < CampaignCatalog.TOTAL_LEVELS) {
                val nextId = result.levelId + 1
                val nextRow = repository.getLevel(nextId)
                    ?: LevelProgressEntity(levelId = nextId, unlocked = false)
                if (!nextRow.unlocked) {
                    repository.upsertLevel(nextRow.copy(unlocked = true))
                    nextUnlocked = nextId
                }
            }
            if (result.victory && result.levelId >= CampaignCatalog.TOTAL_LEVELS && !profile.hardInsaneUnlocked) {
                unlockedHardInsane = true
            }
        } else if (dailyDateKey != null) {
            val prev = repository.getDailyAttempt(dailyDateKey)
            repository.upsertDailyAttempt(
                DailyAttemptEntity(
                    dateKey = dailyDateKey,
                    completed = (prev?.completed == true) || result.victory,
                    bestScore = maxOf(prev?.bestScore ?: 0L, result.score),
                    heroId = result.heroId.wireId,
                ),
            )
        }

        repository.upsertProfile(
            profile.copy(
                credits = profile.credits + result.creditsEarned,
                hardInsaneUnlocked = profile.hardInsaneUnlocked || unlockedHardInsane,
            ),
        )
        repository.recordRun(
            RunRecordEntity(
                levelId = result.levelId,
                heroId = result.heroId.wireId,
                difficultyId = result.difficultyId,
                victory = result.victory,
                score = result.score,
                stars = result.stars,
                elapsedSeconds = result.elapsedSeconds,
                timestampEpochMs = nowMs,
            ),
        )

        val newAchievements = AchievementEvaluator.evaluate(
            result = result,
            totalStars = repository.totalStars(),
            totalUpgradeRanks = repository.totalUpgradeRanks(),
            alreadyUnlocked = repository.getUnlockedAchievements(),
        )
        val bonusCredits = repository.unlockAchievements(newAchievements, nowMs)
        return AwardSummary(
            unlockedNextLevelId = nextUnlocked,
            unlockedHardInsane = unlockedHardInsane,
            newAchievements = newAchievements,
            totalCreditsAwarded = result.creditsEarned + bonusCredits,
        )
    }
}

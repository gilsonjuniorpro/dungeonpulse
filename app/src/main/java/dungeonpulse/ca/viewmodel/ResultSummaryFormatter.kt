package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.AchievementCatalog
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.repository.AwardSummary

data class ResultCardModel(
    val victory: Boolean,
    val starGlyphs: String,
    val formattedTime: String,
    val score: Long,
    val creditsAwarded: Int,
    val clearedRooms: Int,
    val totalRooms: Int,
    val damageTaken: Int,
    val peakCombo: Int,
    val unlockedNextLevelId: Int?,
    val unlockedHardInsane: Boolean,
    val unlockedAchievementTitles: List<String>,
)

/** Formats [RunResult] + [AwardSummary] into a clean display model. */
object ResultSummaryFormatter {
    fun format(result: RunResult, award: AwardSummary): ResultCardModel {
        val totalSec = result.elapsedSeconds.toInt().coerceAtLeast(0)
        val mins = totalSec / 60
        val secs = totalSec % 60
        val stars = result.stars.coerceIn(0, 3)
        return ResultCardModel(
            victory = result.victory,
            starGlyphs = "★".repeat(stars) + "☆".repeat(3 - stars),
            formattedTime = "%02d:%02d".format(mins, secs),
            score = result.score,
            creditsAwarded = award.totalCreditsAwarded,
            clearedRooms = result.clearedRooms,
            totalRooms = result.totalRooms,
            damageTaken = result.damageTaken,
            peakCombo = result.peakCombo,
            unlockedNextLevelId = award.unlockedNextLevelId,
            unlockedHardInsane = award.unlockedHardInsane,
            unlockedAchievementTitles = award.newAchievements.map { AchievementCatalog.spec(it).title },
        )
    }
}

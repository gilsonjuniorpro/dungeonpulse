package dungeonpulse.ca.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dungeonpulse.ca.repository.entity.AchievementEntity
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import dungeonpulse.ca.repository.entity.LevelProgressEntity
import dungeonpulse.ca.repository.entity.ProfileEntity
import dungeonpulse.ca.repository.entity.RunRecordEntity
import dungeonpulse.ca.repository.entity.UnlockedSkinEntity
import dungeonpulse.ca.repository.entity.UpgradeEntity

@Dao
interface DungeonDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    suspend fun getAllLevels(): List<LevelProgressEntity>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId")
    suspend fun getLevel(levelId: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(level: LevelProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevels(levels: List<LevelProgressEntity>)

    @Query("SELECT * FROM hero_upgrades WHERE heroId = :heroId")
    suspend fun getUpgradesForHero(heroId: String): List<UpgradeEntity>

    @Query("SELECT * FROM hero_upgrades")
    suspend fun getAllUpgrades(): List<UpgradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUpgrade(upgrade: UpgradeEntity)

    @Query("SELECT * FROM unlocked_skins")
    suspend fun getUnlockedSkins(): List<UnlockedSkinEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedSkin(skin: UnlockedSkinEntity)

    @Insert
    suspend fun insertRunRecord(record: RunRecordEntity)

    @Query("SELECT * FROM run_records ORDER BY score DESC LIMIT :limit")
    suspend fun getTopRuns(limit: Int = 20): List<RunRecordEntity>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(entity: AchievementEntity)

    @Query("SELECT * FROM daily_attempts WHERE dateKey = :dateKey")
    suspend fun getDailyAttempt(dateKey: String): DailyAttemptEntity?

    @Query("SELECT * FROM daily_attempts ORDER BY dateKey DESC LIMIT :limit")
    suspend fun getRecentDailyAttempts(limit: Int = 14): List<DailyAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyAttempt(attempt: DailyAttemptEntity)
}

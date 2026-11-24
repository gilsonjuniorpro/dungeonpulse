package dungeonpulse.ca.repository

import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.gameplay.EconomyManager
import dungeonpulse.ca.gameplay.HeroSkinCatalog
import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.entity.AchievementEntity
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import dungeonpulse.ca.repository.entity.LevelProgressEntity
import dungeonpulse.ca.repository.entity.ProfileEntity
import dungeonpulse.ca.repository.entity.RunRecordEntity
import dungeonpulse.ca.repository.entity.UnlockedSkinEntity
import dungeonpulse.ca.repository.entity.UpgradeEntity

/**
 * Single source of truth over [DungeonDao] managing seeding, progression, and Armory state.
 */
class DungeonRepository(
    private val dao: DungeonDao,
) {
    /** Guarantees the profile, level 1..15 rows (level 1 unlocked), and default skins exist. */
    suspend fun ensureSeeded(): ProfileEntity {
        val profile = dao.getProfile() ?: ProfileEntity().also { dao.upsertProfile(it) }
        val existingLevels = dao.getAllLevels()
        if (existingLevels.size < CampaignCatalog.TOTAL_LEVELS) {
            val presentIds = existingLevels.map { it.levelId }.toSet()
            val missing = (1..CampaignCatalog.TOTAL_LEVELS)
                .filter { it !in presentIds }
                .map { id -> LevelProgressEntity(levelId = id, unlocked = (id == 1)) }
            if (missing.isNotEmpty()) dao.upsertLevels(missing)
        }
        for (hero in HeroId.entries) {
            dao.insertUnlockedSkin(UnlockedSkinEntity(HeroSkinCatalog.defaultSkin(hero).id))
        }
        return profile
    }

    suspend fun getProfile(): ProfileEntity = ensureSeeded()

    suspend fun getAllLevels(): List<LevelProgressEntity> {
        ensureSeeded()
        return dao.getAllLevels()
    }

    suspend fun totalStars(): Int = getAllLevels().sumOf { it.bestStars }

    suspend fun getUpgradeRanks(heroId: HeroId): Map<UpgradeKind, Int> {
        val rows = dao.getUpgradesForHero(heroId.wireId)
        val map = LinkedHashMap<UpgradeKind, Int>()
        for (row in rows) {
            val kind = UpgradeKind.fromWireId(row.upgradeId) ?: continue
            map[kind] = row.rank
        }
        return map
    }

    suspend fun totalUpgradeRanks(): Int = dao.getAllUpgrades().sumOf { it.rank }

    suspend fun getUnlockedSkinIds(): Set<String> {
        ensureSeeded()
        return dao.getUnlockedSkins().map { it.skinId }.toSet()
    }

    suspend fun selectHero(heroId: HeroId) {
        val profile = ensureSeeded()
        dao.upsertProfile(profile.copy(selectedHeroId = heroId.wireId))
    }

    suspend fun selectDifficulty(mode: DifficultyMode): Boolean {
        val profile = ensureSeeded()
        if (!mode.isUnlocked(profile.hardInsaneUnlocked)) return false
        dao.upsertProfile(profile.copy(selectedDifficultyId = mode.wireId))
        return true
    }

    suspend fun purchaseUpgrade(heroId: HeroId, kind: UpgradeKind): PurchaseOutcome {
        val profile = ensureSeeded()
        val currentRank = getUpgradeRanks(heroId)[kind] ?: 0
        val outcome = EconomyManager.buyUpgrade(profile.credits, kind, currentRank)
        if (outcome is PurchaseOutcome.Success) {
            dao.upsertProfile(profile.copy(credits = outcome.remainingCredits))
            dao.upsertUpgrade(UpgradeEntity(heroId.wireId, kind.wireId, outcome.newRank))
        }
        return outcome
    }

    suspend fun purchaseOrEquipSkin(skinId: String): PurchaseOutcome {
        val skin = HeroSkinCatalog.byId(skinId) ?: return PurchaseOutcome.AlreadyMaxedOrOwned
        val profile = ensureSeeded()
        val owned = getUnlockedSkinIds()
        if (skin.id in owned) {
            equipSkinOnProfile(profile, skin.heroId, skin.id)
            return PurchaseOutcome.Success(profile.credits)
        }
        val outcome = EconomyManager.buySkin(profile.credits, totalStars(), skin, alreadyOwned = false)
        if (outcome is PurchaseOutcome.Success) {
            dao.insertUnlockedSkin(UnlockedSkinEntity(skin.id, System.currentTimeMillis()))
            equipSkinOnProfile(profile.copy(credits = outcome.remainingCredits), skin.heroId, skin.id)
        }
        return outcome
    }

    private suspend fun equipSkinOnProfile(profile: ProfileEntity, heroId: HeroId, skinId: String) {
        val updated = when (heroId) {
            HeroId.Vanguard -> profile.copy(vanguardSkinId = skinId)
            HeroId.Shadow -> profile.copy(shadowSkinId = skinId)
            HeroId.Arcane -> profile.copy(arcaneSkinId = skinId)
        }
        dao.upsertProfile(updated)
    }

    suspend fun getUnlockedAchievements(): Set<AchievementId> =
        dao.getAchievements().mapNotNull { AchievementId.fromWireId(it.achievementId) }.toSet()

    suspend fun unlockAchievements(ids: List<AchievementId>, nowMs: Long = System.currentTimeMillis()): Int {
        var bonusCredits = 0
        for (id in ids) {
            dao.insertAchievement(AchievementEntity(id.wireId, nowMs))
            bonusCredits += id.creditReward
        }
        if (bonusCredits > 0) {
            val profile = ensureSeeded()
            dao.upsertProfile(profile.copy(credits = profile.credits + bonusCredits))
        }
        return bonusCredits
    }

    suspend fun recordRun(record: RunRecordEntity) = dao.insertRunRecord(record)

    suspend fun topRuns(limit: Int = 20): List<RunRecordEntity> = dao.getTopRuns(limit)

    suspend fun getDailyAttempt(dateKey: String): DailyAttemptEntity? = dao.getDailyAttempt(dateKey)

    suspend fun recentDailyAttempts(limit: Int = 14): List<DailyAttemptEntity> = dao.getRecentDailyAttempts(limit)

    suspend fun upsertDailyAttempt(attempt: DailyAttemptEntity) = dao.upsertDailyAttempt(attempt)

    suspend fun upsertLevel(entity: LevelProgressEntity) = dao.upsertLevel(entity)

    suspend fun getLevel(levelId: Int): LevelProgressEntity? = dao.getLevel(levelId)

    suspend fun upsertProfile(profile: ProfileEntity) = dao.upsertProfile(profile)
}

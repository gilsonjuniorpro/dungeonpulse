package dungeonpulse.ca.repository

import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DungeonDatabaseTest {
    @Test
    fun seedsFifteenLevelsPurchasesUpgradeAndUnlocksInsaneAtLevelFifteen() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val service = ProgressAwardService(repo)

            val levels = repo.getAllLevels()
            assertEquals(15, levels.size)
            assertTrue(levels[0].unlocked)
            assertFalse(levels[1].unlocked)

            // Earn credits and buy Vitality upgrade for Arcane
            val lvl15Win = RunResult(15, HeroId.Arcane, true, 120f, 10, 10, 40, 15, 11, 1, 8800L, 400, 3)
            val summary = service.applyRun(lvl15Win)
            assertTrue(summary.unlockedHardInsane)
            assertTrue(repo.selectDifficulty(DifficultyMode.Insane))

            val buy = repo.purchaseUpgrade(HeroId.Arcane, UpgradeKind.Vitality)
            assertTrue(buy is PurchaseOutcome.Success)
            assertEquals(1, repo.getUpgradeRanks(HeroId.Arcane)[UpgradeKind.Vitality])

            val skinBuy = repo.purchaseOrEquipSkin("arcane_frost")
            assertTrue(skinBuy is PurchaseOutcome.Success)
            assertEquals("arcane_frost", repo.getProfile().arcaneSkinId)
            assertEquals(1, repo.topRuns().size)
        } finally {
            db.close()
        }
    }
}

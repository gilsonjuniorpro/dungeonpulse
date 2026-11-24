package dungeonpulse.ca

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.repository.ProgressAwardService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabaseInstrumentedTest {
    @Test
    fun roomPersistsUnlocksStarsCreditsAndUpgradesOnDevice() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = DungeonDatabase.createInMemory(ctx)
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val service = ProgressAwardService(repo)
            repo.ensureSeeded()

            val award1 = service.applyRun(RunResult(1, HeroId.Vanguard, true, 75f, 7, 7, 20, 0, 7, 1, 3200L, 180, 3))
            assertEquals(2, award1.unlockedNextLevelId)
            assertTrue(repo.getLevel(2)!!.unlocked)
            assertEquals(3, repo.totalStars())

            val upgradeOutcome = repo.purchaseUpgrade(HeroId.Vanguard, UpgradeKind.Vitality)
            assertTrue(upgradeOutcome is PurchaseOutcome.Success)

            val award15 = service.applyRun(RunResult(15, HeroId.Vanguard, true, 120f, 10, 10, 40, 20, 10, 1, 7500L, 450, 3))
            assertTrue(award15.unlockedHardInsane)
            assertTrue(repo.getProfile().hardInsaneUnlocked)
        } finally {
            db.close()
        }
    }
}

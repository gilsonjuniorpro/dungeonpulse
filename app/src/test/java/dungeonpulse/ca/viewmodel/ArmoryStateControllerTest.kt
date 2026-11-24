package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArmoryStateControllerTest {
    @Test
    fun loadsWalletAndUpdatesStateAfterUpgradePurchase() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val seeded = repo.ensureSeeded()
            repo.upsertProfile(seeded.copy(credits = 200))

            val ctrl = ArmoryStateController(repo)
            ctrl.load(HeroId.Shadow)
            assertEquals(200, ctrl.state.value.credits)
            val outcome = ctrl.buyUpgrade(UpgradeKind.Swiftness)
            assertTrue(outcome is PurchaseOutcome.Success)
            assertEquals(1, ctrl.state.value.upgradeRanks[UpgradeKind.Swiftness])
        } finally {
            db.close()
        }
    }
}

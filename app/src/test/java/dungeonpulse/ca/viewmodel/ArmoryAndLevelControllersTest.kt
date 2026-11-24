package dungeonpulse.ca.viewmodel

import androidx.test.core.app.ApplicationProvider
import dungeonpulse.ca.gameplay.PurchaseOutcome
import dungeonpulse.ca.gameplay.UpgradeKind
import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArmoryAndLevelControllersTest {
    @Test
    fun armoryUpgradesAndLevelSelectDifficultyWorkEndToEnd() = runBlocking {
        val db = DungeonDatabase.createInMemory(ApplicationProvider.getApplicationContext())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val profile = repo.ensureSeeded()
            repo.upsertProfile(profile.copy(credits = 500))

            val armory = ArmoryStateController(repo)
            armory.load(HeroId.Shadow)
            assertTrue(armory.buyUpgrade(UpgradeKind.Swiftness) is PurchaseOutcome.Success)
            assertEquals(1, armory.state.value.upgradeRanks[UpgradeKind.Swiftness])
            assertTrue(armory.buyOrEquipSkin("shadow_ember") is PurchaseOutcome.Success)
            assertEquals("shadow_ember", armory.state.value.equippedSkinId)

            val levelSelect = LevelSelectStateController(repo)
            levelSelect.load()
            levelSelect.selectBiome(BiomeKind.Forge)
            assertEquals(BiomeKind.Forge, levelSelect.state.value.selectedBiome)
            assertFalse(levelSelect.selectDifficulty(DifficultyMode.Insane))
        } finally {
            db.close()
        }
    }
}

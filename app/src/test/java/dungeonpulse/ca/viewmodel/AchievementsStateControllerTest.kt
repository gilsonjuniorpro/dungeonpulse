package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AchievementsStateControllerTest {
    @Test
    fun reportsUnlockedCountAcrossFifteenMilestones() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            repo.unlockAchievements(listOf(AchievementId.FirstVaultClear, AchievementId.CryptSlayer))
            val ctrl = AchievementsStateController(repo)
            ctrl.load()
            assertEquals(15, ctrl.state.value.totalCount)
            assertEquals(2, ctrl.state.value.unlockedCount)
        } finally {
            db.close()
        }
    }
}

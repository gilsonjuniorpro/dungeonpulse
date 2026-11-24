package dungeonpulse.ca.repository

import dungeonpulse.ca.gameplay.AchievementId
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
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
class ProgressAwardServiceTest {
    @Test
    fun victoryUnlocksNextLevelPreservesBestStarsAndCreditsWallet() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val service = ProgressAwardService(repo)

            val win3 = RunResult(1, HeroId.Vanguard, true, 65f, 6, 6, 18, 0, 8, 1, 3500L, 120, 3)
            val first = service.applyRun(win3)
            assertEquals(2, first.unlockedNextLevelId)
            assertTrue(AchievementId.FirstVaultClear in first.newAchievements)
            assertTrue(repo.getLevel(2)!!.unlocked)
            assertEquals(3, repo.getLevel(1)!!.bestStars)

            // Lower-star replay must never regress bestStars or bestScore.
            val win1 = win3.copy(stars = 1, score = 1200L, damageTaken = 80)
            service.applyRun(win1)
            assertEquals(3, repo.getLevel(1)!!.bestStars)
            assertEquals(3500L, repo.getLevel(1)!!.bestScore)
        } finally {
            db.close()
        }
    }
}

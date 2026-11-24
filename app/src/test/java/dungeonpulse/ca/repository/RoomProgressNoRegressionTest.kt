package dungeonpulse.ca.repository

import androidx.test.core.app.ApplicationProvider
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RunResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomProgressNoRegressionTest {
    @Test
    fun weakerReplayNeverDowngradesStarsScoreOrBestTime() = runBlocking {
        val db = DungeonDatabase.createInMemory(ApplicationProvider.getApplicationContext())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            val service = ProgressAwardService(repo)

            val greatRun = RunResult(1, HeroId.Vanguard, true, 62f, 7, 7, 25, 0, 9, 1, 4200L, 210, 3)
            val weakRun = RunResult(1, HeroId.Vanguard, true, 140f, 5, 7, 14, 65, 3, 0, 1200L, 80, 1)
            val defeatRun = RunResult(1, HeroId.Vanguard, false, 30f, 2, 7, 5, 100, 2, 0, 300L, 25, 0)

            service.applyRun(greatRun)
            service.applyRun(weakRun)
            service.applyRun(defeatRun)

            val row = repo.getLevel(1)!!
            assertEquals(3, row.bestStars)
            assertEquals(4200L, row.bestScore)
            assertEquals(62f, row.bestTimeSeconds, 0.01f)
        } finally {
            db.close()
        }
    }
}

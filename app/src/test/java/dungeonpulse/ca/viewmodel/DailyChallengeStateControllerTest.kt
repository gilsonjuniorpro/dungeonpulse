package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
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
class DailyChallengeStateControllerTest {
    @Test
    fun loadsTodayAttemptAndRecentHistory() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val repo = DungeonRepository(db.dungeonDao())
            repo.upsertDailyAttempt(DailyAttemptEntity("2026-11-24", true, 5400L, "shadow"))
            val ctrl = DailyChallengeStateController(repo, "2026-11-24")
            ctrl.load()
            assertTrue(ctrl.state.value.todayAttempt?.completed == true)
            assertEquals(5400L, ctrl.state.value.todayAttempt?.bestScore)
        } finally {
            db.close()
        }
    }
}

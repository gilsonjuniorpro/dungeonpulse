package dungeonpulse.ca.viewmodel

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.repository.entity.DailyAttemptEntity
import dungeonpulse.ca.util.SettingsStore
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
class SettingsAndDailyControllersTest {
    @Test
    fun persistsSettingsAndDailyAttemptsCleanly() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = SettingsStore(ctx)
        val settingsCtrl = SettingsStateController(store)
        settingsCtrl.update { it.copy(masterVolume = 0.4f, showMinimap = false, localeTag = "pt-BR") }
        assertEquals(0.4f, settingsCtrl.state.value.masterVolume, 0.01f)
        assertFalse(settingsCtrl.state.value.showMinimap)
        assertEquals("pt-BR", settingsCtrl.state.value.localeTag)

        val db = DungeonDatabase.createInMemory(ctx)
        try {
            val repo = DungeonRepository(db.dungeonDao())
            repo.upsertDailyAttempt(DailyAttemptEntity("2026-11-24", completed = true, bestScore = 2900L, heroId = "arcane"))
            val dailyCtrl = DailyChallengeStateController(repo, "2026-11-24")
            dailyCtrl.load()
            assertTrue(dailyCtrl.state.value.todayAttempt?.completed == true)
            assertEquals(2900L, dailyCtrl.state.value.todayAttempt?.bestScore)
        } finally {
            db.close()
        }
    }
}

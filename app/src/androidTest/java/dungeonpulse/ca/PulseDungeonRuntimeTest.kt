package dungeonpulse.ca

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dungeonpulse.ca.match.PulseDungeonActivity
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PulseDungeonRuntimeTest {
    @Test
    fun dungeonActivityBootsGlesRuntimeAndSurvivesPauseResume() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = PulseDungeonActivity.createIntent(ctx, levelId = 1, heroId = "arcane", seed = 2026L)
        ActivityScenario.launch<PulseDungeonActivity>(intent).use { scenario ->
            Thread.sleep(600)
            scenario.onActivity { act ->
                assertFalse(act.isFinishing)
            }
            scenario.moveToState(Lifecycle.State.STARTED)
            Thread.sleep(200)
            scenario.moveToState(Lifecycle.State.RESUMED)
            Thread.sleep(300)
            scenario.onActivity { act ->
                assertFalse(act.isFinishing)
            }
        }
    }
}

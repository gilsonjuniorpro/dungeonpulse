package dungeonpulse.ca

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.AchievementsActivity
import dungeonpulse.ca.ui.activities.DailyChallengeActivity
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyAndAchievementsInstrumentedTest {
    @get:Rule
    val dailyRule = createAndroidComposeRule<DailyChallengeActivity>()

    @Test
    fun dailyChallengeAndAchievementsRenderCleanly() {
        val act = dailyRule.activity
        dailyRule.onNodeWithText(act.getString(R.string.daily_title)).assertIsDisplayed()
        dailyRule.onNodeWithText(act.getString(R.string.daily_launch)).assertIsDisplayed()

        ActivityScenario.launch(AchievementsActivity::class.java).use { scenario ->
            scenario.onActivity { achAct ->
                assertNotNull(achAct)
            }
        }
    }
}

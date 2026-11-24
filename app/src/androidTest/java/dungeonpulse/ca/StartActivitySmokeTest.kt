package dungeonpulse.ca

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.StartActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartActivitySmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<StartActivity>()

    @Test
    fun startActivityBootsInLandscapeAndShowsPrimaryAction() {
        val activity = composeRule.activity
        assertEquals(
            Configuration.ORIENTATION_LANDSCAPE,
            activity.resources.configuration.orientation,
        )
        composeRule.onNodeWithText(activity.getString(R.string.start_title)).assertIsDisplayed()
        composeRule.onNodeWithText(activity.getString(R.string.action_enter_vault)).assertIsDisplayed()
    }
}

package dungeonpulse.ca

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.StartActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartToCampaignTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<StartActivity>()

    @Test
    fun heroSelectionAndHowToPlayOverlayWorkOnDevice() {
        val act = composeRule.activity
        composeRule.onNodeWithText(act.getString(R.string.hero_arcane_name)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.hero_shadow_name)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.nav_campaign)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.nav_armory)).assertIsDisplayed()

        composeRule.onNodeWithText(act.getString(R.string.action_how_to_play)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.htp_controls_title)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.action_got_it)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.action_enter_vault)).assertIsDisplayed()
    }
}

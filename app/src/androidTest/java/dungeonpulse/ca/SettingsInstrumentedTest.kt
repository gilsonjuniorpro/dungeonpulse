package dungeonpulse.ca

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.SettingsActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<SettingsActivity>()

    @Test
    fun settingsDisplaysAudioTogglesAndLocaleSelector() {
        val act = composeRule.activity
        composeRule.onNodeWithText(act.getString(R.string.settings_title)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.settings_master_vol)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.settings_haptics)).assertIsDisplayed()
        composeRule.onNodeWithText("PT-BR").assertIsDisplayed()
    }
}

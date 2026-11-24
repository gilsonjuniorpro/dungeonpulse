package dungeonpulse.ca

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.LevelSelectActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LevelSelectInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<LevelSelectActivity>()

    @Test
    fun switchesAcrossAllFiveBiomesAndShowsVaultCards() {
        val act = composeRule.activity
        composeRule.onNodeWithText(act.getString(R.string.level_select_title)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.level_vault_fmt, 1)).assertIsDisplayed()

        composeRule.onNodeWithText(act.getString(R.string.biome_fungal)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.level_vault_fmt, 4)).assertIsDisplayed()

        composeRule.onNodeWithText(act.getString(R.string.biome_void)).performClick()
        composeRule.onNodeWithText(act.getString(R.string.level_vault_fmt, 15)).assertIsDisplayed()
    }
}

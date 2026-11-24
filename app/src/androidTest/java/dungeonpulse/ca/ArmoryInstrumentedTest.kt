package dungeonpulse.ca

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dungeonpulse.ca.ui.activities.ArmoryActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArmoryInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ArmoryActivity>()

    @Test
    fun switchesHeroesAndDisplaysUpgradeAndSkinSections() {
        val act = composeRule.activity
        composeRule.onNodeWithText(act.getString(R.string.armory_title)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.armory_upgrades_header)).assertIsDisplayed()
        composeRule.onNodeWithText(act.getString(R.string.armory_skins_header)).assertIsDisplayed()

        composeRule.onNodeWithText(act.getString(R.string.hero_shadow_name)).performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Vault Stalker").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Vault Stalker").assertIsDisplayed()

        composeRule.onNodeWithText(act.getString(R.string.hero_arcane_name)).performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Rune Scholar").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Rune Scholar").assertIsDisplayed()
    }
}

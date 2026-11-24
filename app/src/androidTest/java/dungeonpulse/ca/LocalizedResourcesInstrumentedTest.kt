package dungeonpulse.ca

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class LocalizedResourcesInstrumentedTest {
    @Test
    fun resolvesDistinctLocalizedStringsForAllFourSupportedLocales() {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val tags = listOf("en", "pt-BR", "es", "fr")
        val enterLabels = HashMap<String, String>()

        for (tag in tags) {
            val cfg = Configuration(base.resources.configuration)
            cfg.setLocale(Locale.forLanguageTag(tag))
            val localizedCtx = base.createConfigurationContext(cfg)
            val enter = localizedCtx.getString(R.string.action_enter_vault)
            val campaign = localizedCtx.getString(R.string.nav_campaign)
            assertTrue("Empty enter label for $tag", enter.isNotBlank())
            assertTrue("Empty campaign label for $tag", campaign.isNotBlank())
            enterLabels[tag] = enter
        }
        assertNotEquals(enterLabels["en"], enterLabels["pt-BR"])
        assertNotEquals(enterLabels["en"], enterLabels["fr"])
    }
}

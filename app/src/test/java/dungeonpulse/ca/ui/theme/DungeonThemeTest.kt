package dungeonpulse.ca.ui.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonThemeTest {
    @Test
    fun primaryInkAndAccentHaveStrongLuminanceSeparationFromObsidian() {
        val bgLum = DungeonColors.ObsidianVault.luminance()
        val inkLum = DungeonColors.ParchmentInk.luminance()
        val cyanLum = DungeonColors.RuneCyan.luminance()
        assertTrue("Background must stay dark", bgLum < 0.05f)
        assertTrue("Ink must stay legible", inkLum > 0.7f)
        assertTrue("Rune cyan must pop on obsidian", cyanLum > 0.5f)
        assertNotEquals(DungeonColors.RuneCyan, DungeonColors.AgedBronze)
    }
}

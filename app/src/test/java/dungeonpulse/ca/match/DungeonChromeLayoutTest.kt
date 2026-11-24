package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonChromeLayoutTest {
    @Test
    fun controlsFitInsideSafeAreaWithoutOverlap() {
        val safe = DungeonPlayfield.hudSafeBounds()
        val chrome = DungeonChrome(Overlay())
        assertTrue(chrome.hasNonOverlappingButtons())
        assertTrue(chrome.stickCenterX - chrome.stickRadius >= safe.left)
        assertTrue(chrome.stickCenterY + chrome.stickRadius <= safe.bottom)
        assertTrue(chrome.attackBox.right <= safe.right + 0.1f)
        assertTrue(chrome.pauseBox.top >= safe.top)
    }
}

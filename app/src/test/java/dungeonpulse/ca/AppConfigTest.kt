package dungeonpulse.ca

import org.junit.Assert.assertEquals
import org.junit.Test

class AppConfigTest {
    @Test
    fun appIdMatchesPackageRoot() {
        assertEquals("dungeonpulse.ca", DungeonApp.APP_ID)
    }
}

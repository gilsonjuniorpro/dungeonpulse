package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.LootKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PickupToastFormatterTest {
    @Test
    fun mapsKeysAndCreditsWhileSuppressingMinorOrbs() {
        assertEquals(HudToastKind.KeyFound, PickupToastFormatter.toToast(LootKind.VaultKey, 1)?.kind)
        assertEquals(42, PickupToastFormatter.toToast(LootKind.Credits, 42)?.amount)
        assertNull(PickupToastFormatter.toToast(LootKind.HealthOrb, 20))
    }
}

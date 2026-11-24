package dungeonpulse.ca.gameplay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyInventoryTest {
    @Test
    fun consumesKeysSafelyWithoutGoingNegative() {
        val inv = KeyInventory()
        assertFalse(inv.consumeVaultKey())
        inv.addVaultKey(2)
        assertTrue(inv.consumeVaultKey())
        assertEquals(1, inv.vaultKeys)
        inv.grantBossKey()
        assertTrue(inv.consumeBossKey())
        assertFalse(inv.consumeBossKey())
    }
}

package dungeonpulse.ca.gameplay

import dungeonpulse.ca.util.DungeonSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatDamageResolverTest {
    @Test
    fun invulnerableTargetReceivesZeroDamageAndZeroHitStop() {
        val out = CombatDamageResolver.resolve(rawDamage = 40, targetInvulnerable = true)
        assertEquals(0, out.finalDamage)
        assertFalse(out.isCritical)
        assertEquals(0f, out.hitStopSeconds, 0.0001f)
    }

    @Test
    fun armorReducesDamageToMinimumOfOneAndCritsScaleDamage() {
        val heavyArmor = CombatDamageResolver.resolve(rawDamage = 10, flatArmor = 50, critChance = 0f)
        assertEquals(1, heavyArmor.finalDamage)

        val guaranteedCrit = CombatDamageResolver.resolve(
            rawDamage = 20,
            flatArmor = 3,
            critChance = 1f,
            rng = DungeonSeed(11L),
        )
        assertTrue(guaranteedCrit.isCritical)
        assertEquals(30, guaranteedCrit.finalDamage)
        assertEquals(CombatDamageResolver.CRIT_HIT_STOP, guaranteedCrit.hitStopSeconds, 0.0001f)
    }
}

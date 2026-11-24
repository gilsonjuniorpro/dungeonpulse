package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VanguardCombatTest {
    @Test
    fun cleaveFiresOnFacingAngleAndEnforcesCooldown() {
        val hero = HeroState.create(HeroId.Vanguard, 200f, 200f).apply { setAim(1f, 0f) }
        val combat = VanguardCombat()

        val swing = combat.tryAttack(hero, damageBonus = 4)
        assertNotNull(swing)
        assertEquals(hero.spec.attackDamage + 4, swing!!.damage)
        assertTrue(swing.hitbox.overlapsCircle(250f, 200f, 12f))
        assertNull(combat.tryAttack(hero))

        combat.update(hero.spec.attackCooldownSeconds)
        assertNotNull(combat.tryAttack(hero))
    }
}

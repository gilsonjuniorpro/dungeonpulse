package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyHitFeedbackTest {
    @Test
    fun appliesDamageFlashKnockbackAndFlagsKillOnLethalHit() {
        val physics = KnockbackPhysics()
        val enemy = EnemyEntity().apply { init(10, EnemyKind.Bruiser, 200f, 200f) }
        physics.registerActor(enemy.id, enemy.node, diameter = 30f, mass = enemy.spec.mass)

        val first = EnemyHitFeedback.applyHit(
            enemy = enemy,
            rawDamage = 22,
            knockbackDirX = 1f,
            knockbackDirY = 0f,
            knockbackForce = 240f,
            physics = physics,
            critChance = 0f,
        )
        assertTrue(first.damageApplied > 0)
        assertFalse(first.killed)
        assertTrue(enemy.hitFlashRemaining > 0f)
        assertTrue(physics.body(enemy.id)!!.velocity.velocityX > 0f)

        val lethal = EnemyHitFeedback.applyHit(
            enemy = enemy,
            rawDamage = 200,
            knockbackDirX = 1f,
            knockbackDirY = 0f,
            knockbackForce = 240f,
            physics = physics,
            critChance = 0f,
        )
        assertTrue(lethal.killed)
    }
}

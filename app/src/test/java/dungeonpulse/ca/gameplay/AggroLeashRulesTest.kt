package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AggroLeashRulesTest {
    @Test
    fun enforcesAggroRadiusLineOfSightAndLeashDistance() {
        val enemy = EnemyEntity().apply { init(1, EnemyKind.Bruiser, 100f, 100f) }
        assertTrue(AggroLeashRules.shouldAggro(enemy, 200f, 100f, hasLineOfSight = true))
        assertFalse(AggroLeashRules.shouldAggro(enemy, 200f, 100f, hasLineOfSight = false))
        assertFalse(AggroLeashRules.shouldAggro(enemy, 700f, 100f, hasLineOfSight = true))

        enemy.setPosition(700f, 100f)
        assertTrue(AggroLeashRules.shouldLeash(enemy))
        assertFalse(AggroLeashRules.reachedAnchor(enemy))

        enemy.setPosition(105f, 102f)
        assertTrue(AggroLeashRules.reachedAnchor(enemy))
    }
}

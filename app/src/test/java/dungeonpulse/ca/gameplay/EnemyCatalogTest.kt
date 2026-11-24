package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.EnemyKind
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyCatalogTest {
    @Test
    fun enemyArchetypesPreserveDistinctRoles() {
        val bruiser = EnemyCatalog.spec(EnemyKind.Bruiser)
        val cultist = EnemyCatalog.spec(EnemyKind.Cultist)
        val runner = EnemyCatalog.spec(EnemyKind.Runner)
        val golem = EnemyCatalog.spec(EnemyKind.Golem)
        val warden = EnemyCatalog.spec(EnemyKind.Warden)
        val boss = EnemyCatalog.spec(EnemyKind.Boss)

        assertTrue(runner.moveSpeed > bruiser.moveSpeed && runner.moveSpeed > golem.moveSpeed)
        assertTrue(golem.mass > bruiser.mass && golem.armor > bruiser.armor)
        assertTrue(cultist.isRanged && warden.isElite && warden.maxShield > 0)
        assertTrue(boss.maxHp > golem.maxHp * 3)
    }
}

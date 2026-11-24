package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.DailyMutator
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertTrue
import org.junit.Test

class DifficultyModifiersTest {
    @Test
    fun insaneSpawnsMoreElitesAndHigherHpThanNormal() {
        val normal = PlayableVaultSession(DungeonLaunchConfig(levelId = 5, heroId = "arcane", seed = 777L, difficultyId = "normal"))
        val insane = PlayableVaultSession(DungeonLaunchConfig(levelId = 5, heroId = "arcane", seed = 777L, difficultyId = "insane"))
        normal.buildStage(Overlay())
        insane.buildStage(Overlay())

        val combatRoom = normal.graph.rooms.first { it.kind == RoomKind.Combat }
        normal.transitions.enterRoom(combatRoom.id)
        insane.transitions.enterRoom(combatRoom.id)

        val normalTotalHp = normal.enemies.activeEnemies.sumOf { it.hp }
        val insaneTotalHp = insane.enemies.activeEnemies.sumOf { it.hp }
        assertTrue(insane.enemies.activeEnemies.size > normal.enemies.activeEnemies.size)
        assertTrue(insaneTotalHp > normalTotalHp)
    }

    @Test
    fun glassCannonMutatorRaisesDamageAndReducesMaxHp() {
        val base = PlayableVaultSession(DungeonLaunchConfig(levelId = 1, heroId = "shadow", seed = 55L))
        val glass = PlayableVaultSession(
            DungeonLaunchConfig(
                levelId = 1,
                heroId = "shadow",
                seed = 55L,
                dailyDateKey = "2026-11-24",
                mutatorId = DailyMutator.GlassCannon.wireId,
            ),
        )
        assertTrue(glass.hero.spec.attackDamage > base.hero.spec.attackDamage)
        assertTrue(glass.hero.spec.maxHp < base.hero.spec.maxHp)
    }
}

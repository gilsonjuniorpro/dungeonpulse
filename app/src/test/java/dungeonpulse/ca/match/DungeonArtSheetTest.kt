package dungeonpulse.ca.match

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class DungeonArtSheetTest {
    @Test
    fun syntheticAtlasMapsEveryHeroEnemyTileAndHudIconSlot() {
        val sheet = DungeonArtSheet.syntheticForTest()
        assertEquals(DungeonArtSheet.ATLAS_WIDTH, sheet.atlas.width)
        assertEquals(DungeonArtSheet.ATLAS_HEIGHT, sheet.atlas.height)
        for (hero in HeroId.entries) {
            assertNotNull(sheet.hero(hero))
        }
        for (enemy in EnemyKind.entries) {
            assertNotNull(sheet.enemy(enemy))
        }
        assertNotNull(sheet.iconAttack)
        assertNotNull(sheet.iconDash)
        assertNotNull(sheet.iconSpecial)
        assertNotNull(sheet.joystickBase)
        assertNotNull(sheet.joystickKnob)
    }
}

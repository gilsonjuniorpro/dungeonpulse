package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.model.BiomeKind
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LevelSelectStateControllerTest {
    @Test
    fun exposesFifteenLevelsAndBlocksHardModeBeforeLevelFifteenClear() = runBlocking {
        val db = DungeonDatabase.createInMemory(RuntimeEnvironment.getApplication())
        try {
            val ctrl = LevelSelectStateController(DungeonRepository(db.dungeonDao()))
            ctrl.load()
            assertEquals(15, ctrl.state.value.levels.size)
            assertTrue(ctrl.state.value.levels.first().unlocked)
            assertFalse(ctrl.selectDifficulty(DifficultyMode.Hard))
            ctrl.selectBiome(BiomeKind.Forge)
            assertEquals(BiomeKind.Forge, ctrl.state.value.selectedBiome)
        } finally {
            db.close()
        }
    }
}

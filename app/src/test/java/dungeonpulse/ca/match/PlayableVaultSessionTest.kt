package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayableVaultSessionTest {
    @Test
    fun buildsPlayableStageStepsSimulationAndRendersWorldLightsAndOverlay() {
        val session = PlayableVaultSession(DungeonLaunchConfig(levelId = 1, heroId = "arcane", seed = 2026L))
        val overlay = Overlay()
        val stage = session.buildStage(overlay)

        session.onMoveStick(1f, 0f)
        session.onAttackDown()
        repeat(20) { session.loop.update(DungeonPlayfield.FIXED_DT) }
        session.onSpecialPress()
        session.loop.update(DungeonPlayfield.FIXED_DT)

        val draw = RecordingDrawContext()
        stage.render(draw, session.cameraRig.camera)
        overlay.render(draw, session.cameraRig.camera)

        assertTrue("Expected projectiles spawned from primary + Rune Nova", session.projectiles.activeProjectiles.isNotEmpty())
        assertTrue("Expected rich draw list for tiles, torches, hero, and overlay", draw.commands.size > 40)
    }
}

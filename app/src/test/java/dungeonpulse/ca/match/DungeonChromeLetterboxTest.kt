package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonChromeLetterboxTest {
    @Test
    fun touchRoutingHitsAttackAndPauseAcrossWideStandardAndTabletDisplays() {
        val displays = listOf(
            2400 to 1080, // 20:9 tall phone in landscape (pillarboxed)
            1920 to 1080, // 16:9 exact match
            1600 to 1200, // 4:3 tablet (letterboxed top/bottom)
        )
        for ((surfaceW, surfaceH) in displays) {
            var attacks = 0
            var pauses = 0
            val camera = Camera(0f, 0f, DungeonPlayfield.WIDTH, DungeonPlayfield.HEIGHT)
            val overlay = Overlay()
            camera.overlay = overlay
            val chrome = DungeonChrome(
                overlay = overlay,
                listener = object : DungeonChromeListener {
                    override fun onAttackDown() { attacks++ }
                    override fun onPausePress() { pauses++ }
                },
            )
            val pulse = Pulse(
                PulseSettings(
                    camera = camera,
                    resolutionFit = ResolutionFit.Letterbox(DungeonPlayfield.WIDTH, DungeonPlayfield.HEIGHT),
                    stepper = FixedStep(60),
                ),
            )
            pulse.resize(surfaceW, surfaceH)

            val attackSurf = camera.worldToSurface(chrome.attackBox.centerX, chrome.attackBox.centerY)
            assertTrue(pulse.handlePointer(Pointer(0, attackSurf.x, attackSurf.y, Pointer.Kind.Down)))
            assertEquals("Attack failed on ${surfaceW}x$surfaceH", 1, attacks)

            val pauseSurf = camera.worldToSurface(chrome.pauseBox.centerX, chrome.pauseBox.centerY)
            assertTrue(pulse.handlePointer(Pointer(1, pauseSurf.x, pauseSurf.y, Pointer.Kind.Down)))
            assertEquals("Pause failed on ${surfaceW}x$surfaceH", 1, pauses)
        }
    }
}

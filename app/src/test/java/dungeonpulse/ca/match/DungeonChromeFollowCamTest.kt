package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.view.BoundCamera
import dungeonpulse.ca.pulse.world.Overlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DungeonChromeFollowCamTest {
    @Test
    fun overlayPositionAndTouchHotspotsTrackPannedFollowCamera() {
        val camera = BoundCamera(0f, 0f, DungeonPlayfield.WIDTH, DungeonPlayfield.HEIGHT, BoundingBox(0f, 0f, 3200f, 2000f))
        val overlay = Overlay()
        camera.overlay = overlay

        var attacks = 0
        var dashes = 0
        val chrome = DungeonChrome(
            overlay = overlay,
            listener = object : DungeonChromeListener {
                override fun onAttackDown() { attacks++ }
                override fun onDashPress() { dashes++ }
            },
        )

        val pulse = Pulse(
            PulseSettings(
                camera = camera,
                resolutionFit = ResolutionFit.Letterbox(DungeonPlayfield.WIDTH, DungeonPlayfield.HEIGHT),
                stepper = FixedStep(60),
            ),
        )
        pulse.resize(2410, 1080)

        // Pan follow-cam deep into the floor (far away from origin 0,0)
        camera.setCenter(1800f, 1100f)
        chrome.syncToCamera(camera)

        assertEquals(camera.minX, overlay.x, 0.01f)
        assertEquals(camera.minY, overlay.y, 0.01f)

        val attackSurface = camera.worldToSurface(chrome.attackBox.centerX, chrome.attackBox.centerY)
        assertTrue(pulse.handlePointer(Pointer(0, attackSurface.x, attackSurface.y, Pointer.Kind.Down)))
        assertEquals(1, attacks)

        val dashSurface = camera.worldToSurface(chrome.dashBox.centerX, chrome.dashBox.centerY)
        assertTrue(pulse.handlePointer(Pointer(1, dashSurface.x, dashSurface.y, Pointer.Kind.Down)))
        assertEquals(1, dashes)
    }
}

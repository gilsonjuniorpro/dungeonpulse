package dungeonpulse.ca.pulse

import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.light.PointLight
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.view.BoundCamera
import dungeonpulse.ca.pulse.view.CameraShake
import dungeonpulse.ca.pulse.world.Overlay
import dungeonpulse.ca.pulse.world.Rectangle
import dungeonpulse.ca.pulse.world.Stage
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PulseDrawOrderTest {
    @Test
    fun stageAndLightsDrawBeforeOverlayHud() {
        val camera = BoundCamera(0f, 0f, 960f, 540f, BoundingBox(0f, 0f, 1920f, 1080f))
        val overlay = Overlay().apply {
            this += Rectangle(80f, 20f).apply { setPosition(24f, 24f) }
        }
        camera.overlay = overlay
        val pulse = Pulse(
            PulseSettings(
                camera = camera,
                resolutionFit = ResolutionFit.Letterbox(960f, 540f),
                stepper = FixedStep(60),
            ),
        )

        val stage = Stage()
        val floorRect = Rectangle(48f, 48f).apply { zIndex = 0 }
        val torch = PointLight(radius = 96f, rings = 3).apply {
            zIndex = 10
            color.set(0.95f, 0.65f, 0.35f, 0.6f)
        }
        stage += torch
        stage += floorRect
        stage.sortByZIndex()
        pulse.stage = stage

        val draw = RecordingDrawContext()
        pulse.render(draw)

        val floorIndex = draw.commands.indexOfFirst { it == "rectangle(0.0,0.0,48.0,48.0)" }
        val lightIndex = draw.commands.indexOfFirst { it.startsWith("circle(") }
        val hudIndex = draw.commands.indexOfFirst { it == "rectangle(0.0,0.0,80.0,20.0)" }

        assertTrue("Floor should draw", floorIndex >= 0)
        assertTrue("Light should draw after floor", lightIndex > floorIndex)
        assertTrue("Overlay HUD should draw last", hudIndex > lightIndex)
    }

    @Test
    fun cameraShakeMovesProjectionWithoutDriftingSurfaceToWorld() {
        val camera = BoundCamera(0f, 0f, 960f, 540f, BoundingBox(0f, 0f, 1920f, 1080f))
        camera.surfaceX = 0
        camera.surfaceY = 0
        camera.surfaceWidth = 1920
        camera.surfaceHeight = 1080
        val before = camera.surfaceToWorld(960f, 540f)

        val shake = CameraShake(camera, random = Random(42))
        shake.magnitude = 14f
        shake.burst(0.9f)
        shake.update(0.016f)

        val after = camera.surfaceToWorld(960f, 540f)
        assertEquals(before.x, after.x, 0.001f)
        assertEquals(before.y, after.y, 0.001f)
        assertTrue(camera.renderMinX != camera.minX || camera.renderMinY != camera.minY)
    }
}

/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import dungeonpulse.ca.pulse.collide.Collision
import dungeonpulse.ca.pulse.collide.Overlap
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.loop.FrameClock
import dungeonpulse.ca.pulse.loop.LimitStep
import dungeonpulse.ca.pulse.loop.Stepper
import dungeonpulse.ca.pulse.loop.VariableStep
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.phys.Velocity
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import dungeonpulse.ca.pulse.world.Stage

class PulseTest {

    private fun pulse(stepper: Stepper = VariableStep): Pulse {
        val camera = Camera(0f, 0f, 800f, 480f)
        return Pulse(
            PulseSettings(
                camera = camera,
                resolutionFit = ResolutionFit.Letterbox(800f, 480f),
                stepper = stepper,
            ),
        )
    }

    @Test
    fun updateAdvancesStage() {
        val runtime = pulse()
        val stage = Stage()
        val node = Node()
        stage.attach(node)
        val velocity = Velocity(node).also { it.setVelocity(10f, 0f) }
        node.addUpdater(velocity)
        runtime.stage = stage
        runtime.update(0.5f)
        assertEquals(5f, node.x, 0.0001f)
        assertEquals(0.5f, runtime.elapsedSeconds, 0f)
    }

    @Test
    fun advanceUsesClockAndStart() {
        val runtime = pulse()
        runtime.start()
        runtime.advance(0L)
        runtime.advance(200_000_000L)
        assertEquals(0.2f, runtime.elapsedSeconds, 0.0001f)
        runtime.pause()
        runtime.advance(400_000_000L)
        assertEquals(0.2f, runtime.elapsedSeconds, 0.0001f)
        assertFalse(runtime.isRunning)
    }

    @Test
    fun letterboxCentersWideSurface() {
        val resolutionFit = ResolutionFit.Letterbox(800f, 480f)
        val view = resolutionFit.viewport(1920, 1080)
        assertEquals(1080f, view.height, 0.1f)
        assertTrue(view.x > 0f)
        assertEquals(0f, view.y, 0f)
    }

    @Test
    fun letterboxFillsWhenSurfaceMatchesDesign() {
        val resolutionFit = ResolutionFit.Letterbox(2340f, 1080f)
        val view = resolutionFit.viewport(2340, 1080)
        assertEquals(0f, view.x, 0f)
        assertEquals(0f, view.y, 0f)
        assertEquals(2340f, view.width, 0f)
        assertEquals(1080f, view.height, 0f)
    }

    @Test
    fun resizeAppliesFitToCamera() {
        val runtime = pulse()
        runtime.resize(1920, 1080)
        assertEquals(1920, runtime.surfaceWidth)
        assertTrue(runtime.camera.surfaceWidth < 1920)
        assertEquals(1080, runtime.camera.surfaceHeight)
    }

    @Test
    fun systemsSnapshotAllowsAddDuringUpdate() {
        val runtime = pulse()
        var extraTicks = 0
        val extra = dungeonpulse.ca.pulse.Updatable { extraTicks++ }
        runtime.addSystem(
            dungeonpulse.ca.pulse.Updatable { runtime.addSystem(extra) },
        )
        runtime.update(0.016f)
        assertEquals(0, extraTicks)
        runtime.update(0.016f)
        assertEquals(1, extraTicks)
    }

    @Test
    fun interpolationAlphaComesFromFixedStep() {
        val runtime = pulse(FixedStep(10))
        runtime.start()
        runtime.advance(0L)
        runtime.advance(150_000_000L)
        assertEquals(0.5f, runtime.interpolationAlpha, 0.0001f)
    }

    @Test
    fun interpolationAlphaIsOneOnVariableStep() {
        val runtime = pulse()
        assertEquals(1f, runtime.interpolationAlpha, 0f)
    }
}

class LoopTest {

    @Test
    fun frameClockClampsSpiral() {
        val clock = FrameClock(maxDeltaSeconds = 0.25f)
        clock.advance(0L)
        val deltaSeconds = clock.advance(2_000_000_000L)
        assertEquals(0.25f, deltaSeconds, 0f)
    }

    @Test
    fun frameClockFirstSampleIsZero() {
        val clock = FrameClock()
        assertEquals(0f, clock.advance(1_000_000_000L), 0f)
        assertEquals(0.016f, clock.advance(1_016_000_000L), 0.0001f)
    }

    @Test
    fun fixedStepCatchesUp() {
        val step = FixedStep(10)
        var ticks = 0
        step.consume(0.25f) { ticks++ }
        assertEquals(2, ticks)
        assertEquals(0.05f, step.leftoverSeconds, 0.0001f)
    }

    @Test
    fun fixedStepSixtyCapsCatchUp() {
        val step = FixedStep(60)
        var ticks = 0
        step.consume(1f) { ticks++ }
        assertEquals(8, ticks)
    }

    @Test
    fun limitStepDropsSurplus() {
        val step = LimitStep(10f)
        var ticks = 0
        var last = 0f
        step.consume(0.25f) { deltaSeconds ->
            ticks++
            last = deltaSeconds
        }
        assertEquals(1, ticks)
        assertEquals(0.1f, last, 0.0001f)
    }
}

class VelocityTest {

    @Test
    fun accelerationBuildsVelocity() {
        val node = Node()
        val velocity = Velocity(node)
        velocity.setAcceleration(10f, 0f)
        velocity.update(1f)
        assertEquals(10f, velocity.velocityX, 0.0001f)
        assertEquals(10f, node.x, 0.0001f)
    }

    @Test
    fun maxSpeedCaps() {
        val node = Node()
        val velocity = Velocity(node)
        velocity.setVelocity(100f, 0f)
        velocity.maxSpeed = 10f
        velocity.update(0.1f)
        assertEquals(10f, velocity.velocityX, 0.0001f)
    }

    @Test
    fun dragSlows() {
        val node = Node()
        val velocity = Velocity(node)
        velocity.setVelocity(10f, 0f)
        velocity.drag = 1f
        velocity.update(0.5f)
        assertTrue(velocity.velocityX < 10f)
        assertTrue(velocity.velocityX > 0f)
    }
}

class CollisionTest {

    @Test
    fun boxesOverlap() {
        assertTrue(Collision.overlaps(BoundingBox(0f, 0f, 10f, 10f), BoundingBox(5f, 5f, 10f, 10f)))
        assertFalse(Collision.overlaps(BoundingBox(0f, 0f, 10f, 10f), BoundingBox(11f, 0f, 10f, 10f)))
    }

    @Test
    fun circlesTouch() {
        assertTrue(Collision.overlapsCircles(0f, 0f, 5f, 8f, 0f, 4f))
        assertFalse(Collision.overlapsCircles(0f, 0f, 5f, 20f, 0f, 4f))
    }

    @Test
    fun overlapFiresOnceOnEnter() {
        val first = Node()
        val second = Node()
        second.setPosition(100f, 0f)
        var hits = 0
        val overlap = Overlap(first, 10f, 10f, second, 10f, 10f) { hits++ }
        overlap.update(0f)
        assertEquals(0, hits)
        second.setPosition(5f, 0f)
        overlap.update(0f)
        overlap.update(0f)
        assertEquals(1, hits)
    }

    @Test
    fun orientedDetectsRotatedOverlap() {
        val first = Node()
        val second = Node()
        second.setPosition(8f, -2f)
        second.rotation = 45f
        assertTrue(Collision.overlapsOriented(first, 10f, 10f, second, 10f, 10f))
    }
}

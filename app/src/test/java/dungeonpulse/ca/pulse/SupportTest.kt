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
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.pulse.fx.Emitter
import dungeonpulse.ca.pulse.fx.ParticlePlan
import dungeonpulse.ca.pulse.gfx.OpenGlDrawContext
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.input.TouchButton
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.time.Timer
import kotlin.random.Random

class PoolTest {

    @Test
    fun reusesInstances() {
        val pool = Pool(factory = { mutableListOf<Int>() }, onRecycle = { it.clear() })
        val first = pool.obtain()
        first += 1
        pool.recycle(first)
        val second = pool.obtain()
        assertTrue(first === second)
        assertTrue(second.isEmpty())
        assertEquals(1, pool.createdCount)
    }
}

class EmitterTest {

    @Test
    fun burstThenExpire() {
        val emitter = Emitter(
            origin = Vector2(0f, 0f),
            plan = ParticlePlan(life = 0.5f..0.5f, speed = 0f..0f),
            random = Random(1),
        )
        emitter.burst(5)
        assertEquals(5, emitter.count)
        emitter.update(0.6f)
        assertEquals(0, emitter.count)
    }
}

class MixerTest {

    @Test
    fun levelsMultiply() {
        val mixer = Mixer()
        mixer.master = 0.5f
        mixer.sound = 0.5f
        assertEquals(0.25f, mixer.sampleLevel(1f), 0.0001f)
        mixer.mute()
        assertEquals(0f, mixer.sampleLevel(), 0f)
    }
}

class TextureAtlasTest {

    @Test
    fun sliceUvs() {
        val atlas = TextureAtlas(256, 128)
        val slice = atlas.region(64, 0, 64, 64)
        assertEquals(0.25f, slice.u0, 0.0001f)
        assertEquals(0.5f, slice.u1, 0.0001f)
        assertEquals(0.5f, slice.v1, 0.0001f)
    }

    @Test
    fun tilesFillGrid() {
        val tiles = TextureAtlas(64, 32).tiles(16, 16, 4, 2)
        assertEquals(8, tiles.size)
        assertEquals(48, tiles.last().x)
        assertEquals(16, tiles.last().y)
    }
}

class JoystickTest {

    @Test
    fun stickNormalizesInsideRadius() {
        val joystick = Joystick(0f, 0f, 50f)
        joystick.onPointer(Pointer(0, 50f, 0f, Pointer.Kind.Down))
        assertEquals(1f, joystick.axisX, 0.0001f)
        assertEquals(0f, joystick.axisY, 0.0001f)
        joystick.onPointer(Pointer(0, 0f, 0f, Pointer.Kind.Up))
        assertFalse(joystick.isActive)
        assertEquals(0f, joystick.axisX, 0f)
    }

    @Test
    fun buttonPressAndRelease() {
        var presses = 0
        var releases = 0
        val button = TouchButton(BoundingBox(0f, 0f, 20f, 20f), onPress = { presses++ }, onRelease = { releases++ })
        button.onPointer(Pointer(1, 5f, 5f, Pointer.Kind.Down))
        button.onPointer(Pointer(1, 5f, 5f, Pointer.Kind.Up))
        assertEquals(1, presses)
        assertEquals(1, releases)
        assertFalse(button.isPressed)
    }
}

class TimerTest {

    @Test
    fun firesOnceThenDisarms() {
        var count = 0
        val timer = Timer(1f) { count++ }
        timer.update(0.5f)
        assertEquals(0, count)
        timer.update(0.5f)
        timer.update(1f)
        assertEquals(1, count)
        assertFalse(timer.isArmed)
    }

    @Test
    fun repeats() {
        var count = 0
        val timer = Timer(0.5f, isRepeating = true) { count++ }
        timer.update(1.2f)
        assertEquals(1, count)
        timer.update(0.4f)
        assertEquals(2, count)
    }
}

class OpenGlDrawContextMatrixTest {

    @Test
    fun affineBecomesColumnMajor4x4() {
        val source = AffineMatrix(xx = 2f, xy = 3f, yx = 4f, yy = 5f, translateX = 6f, translateY = 7f)
        val destination = FloatArray(16)
        OpenGlDrawContext.writeColumnMajor4x4(source, destination)
        assertEquals(2f, destination[0], 0f)
        assertEquals(3f, destination[1], 0f)
        assertEquals(4f, destination[4], 0f)
        assertEquals(5f, destination[5], 0f)
        assertEquals(6f, destination[12], 0f)
        assertEquals(7f, destination[13], 0f)
        assertEquals(1f, destination[10], 0f)
        assertEquals(1f, destination[15], 0f)
    }
}

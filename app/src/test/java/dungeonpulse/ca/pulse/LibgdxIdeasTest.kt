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
import dungeonpulse.ca.pulse.asset.AssetStore
import dungeonpulse.ca.pulse.collide.Collision
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.gfx.BitmapFont
import dungeonpulse.ca.pulse.gfx.NinePatch
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.gfx.SpriteBatch
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.input.GestureAdapter
import dungeonpulse.ca.pulse.input.GestureDetector
import dungeonpulse.ca.pulse.input.InputAdapter
import dungeonpulse.ca.pulse.input.InputMultiplexer
import dungeonpulse.ca.pulse.input.Keys
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.log.Logger
import dungeonpulse.ca.pulse.loop.FrameClock
import dungeonpulse.ca.pulse.math.Align
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Circle
import dungeonpulse.ca.pulse.math.MathUtils
import dungeonpulse.ca.pulse.math.Scaling
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.motion.Ease
import dungeonpulse.ca.pulse.pool.Pool
import dungeonpulse.ca.pulse.pool.Poolable
import dungeonpulse.ca.pulse.screen.ScreenAdapter
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.view.Viewport

class MathUtilsTest {

    @Test
    fun lerpClampAndWrap() {
        assertEquals(5f, MathUtils.lerp(0f, 10f, 0.5f), 0f)
        assertEquals(3f, MathUtils.clamp(10f, 0f, 3f), 0f)
        assertEquals(1f, MathUtils.wrap(5f, 0f, 4f), 0f)
        assertTrue(MathUtils.isEqual(1f, 1.0000005f, 0.001f))
    }

    @Test
    fun powerOfTwo() {
        assertEquals(1, MathUtils.nextPowerOfTwo(0))
        assertEquals(8, MathUtils.nextPowerOfTwo(5))
        assertTrue(MathUtils.isPowerOfTwo(16))
        assertFalse(MathUtils.isPowerOfTwo(12))
    }

    @Test
    fun degreesRoundTrip() {
        val radians = MathUtils.degreesToRadians(180f)
        assertEquals(kotlin.math.PI.toFloat(), radians, 0.0001f)
        assertEquals(180f, MathUtils.radiansToDegrees(radians), 0.001f)
        assertEquals(-1f, MathUtils.cosDegrees(180f), 0.0001f)
    }
}

class AlignTest {

    @Test
    fun offsets() {
        assertEquals(0f, Align.offsetX(Align.LEFT, 20f), 0f)
        assertEquals(20f, Align.offsetX(Align.RIGHT, 20f), 0f)
        assertEquals(10f, Align.offsetX(Align.CENTER, 20f), 0f)
        assertTrue(Align.isTop(Align.LEFT or Align.TOP))
    }
}

class ScalingViewportTest {

    @Test
    fun fitLetterboxesWideSurface() {
        val out = Scaling.Fit.apply(800f, 480f, 1920f, 1080f)
        assertEquals(1800f, out.x, 0.1f)
        assertEquals(1080f, out.y, 0.1f)
    }

    @Test
    fun viewportFitCenters() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val viewport = Viewport(800f, 480f, Scaling.Fit, camera)
        viewport.apply(1920, 1080)
        assertTrue(camera.surfaceX > 0)
        assertEquals(0, camera.surfaceY)
        assertEquals(1080, camera.surfaceHeight)
        assertEquals(800f, camera.width, 0.1f)
    }

    @Test
    fun viewportExtendGrowsWorld() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val viewport = Viewport(800f, 480f, Scaling.Extend, camera)
        viewport.apply(1920, 1080)
        assertEquals(0, camera.surfaceX)
        assertEquals(1920, camera.surfaceWidth)
        assertTrue(camera.width > 800f)
    }

    @Test
    fun viewportFillCoversSurface() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val viewport = Viewport(800f, 480f, Scaling.Fill, camera)
        viewport.apply(1920, 1080)
        assertEquals(0, camera.surfaceX)
        assertEquals(1920, camera.surfaceWidth)
        assertEquals(1080, camera.surfaceHeight)
        assertEquals(800f, camera.width, 0.01f)
        assertTrue(camera.height < 480f)
    }
}

class CircleCollisionTest {

    @Test
    fun circleContainsAndOverlaps() {
        val circle = Circle(0f, 0f, 5f)
        assertTrue(circle.contains(3f, 4f))
        assertFalse(circle.contains(5f, 5f))
        assertTrue(circle.overlaps(Circle(8f, 0f, 4f)))
        assertTrue(Collision.overlaps(circle, BoundingBox(-1f, -1f, 2f, 2f)))
        assertFalse(Collision.overlaps(circle, BoundingBox(20f, 20f, 2f, 2f)))
    }
}

class Vector2LibgdxTest {

    @Test
    fun dstDotLimitRotate() {
        val vector = Vector2(3f, 4f)
        assertEquals(5f, vector.dst(0f, 0f), 0.0001f)
        assertEquals(11f, vector.dot(Vector2(1f, 2f)), 0.0001f)
        vector.limit(2.5f)
        assertEquals(2.5f, vector.length(), 0.0001f)
        val rotated = Vector2(1f, 0f).rotate(90f)
        assertEquals(0f, rotated.x, 0.0001f)
        assertEquals(1f, rotated.y, 0.0001f)
        vector.set(0f, 0f).lerp(Vector2(10f, 0f), 0.5f)
        assertEquals(5f, vector.x, 0f)
    }
}

class EaseLibgdxTest {

    @Test
    fun bounceAndElasticReachEnd() {
        assertEquals(1f, Ease.BounceOut.interpolate(1f), 0f)
        assertEquals(0f, Ease.BounceIn.interpolate(0f), 0f)
        assertEquals(1f, Ease.ElasticOut.interpolate(1f), 0f)
        assertEquals(Ease.BackOut.interpolate(0.5f), Ease.Swing.interpolate(0.5f), 0f)
        val mid = Ease.BounceOut.interpolate(0.5f)
        assertTrue(mid > 0f && mid < 1.2f)
    }
}

class LoggerTest {

    @Test
    fun filtersDebugWhenInfo() {
        val lines = mutableListOf<String>()
        val logger = Logger("Test", Logger.Level.Info) { lines += it }
        logger.debug("hidden")
        logger.info("shown")
        logger.warn("also")
        assertEquals(2, lines.size)
        assertTrue(lines[0].contains("INFO"))
    }

    @Test
    fun noneSilences() {
        val lines = mutableListOf<String>()
        val logger = Logger("Test", Logger.Level.None) { lines += it }
        logger.error("nope")
        assertTrue(lines.isEmpty())
    }
}

class PoolableTest {

    private class PooledCounter : Poolable {
        var value: Int = 0
        override fun reset() {
            value = 0
        }
    }

    @Test
    fun recycleResets() {
        val pool = Pool(factory = { PooledCounter() })
        val item = pool.obtain()
        item.value = 9
        pool.recycle(item)
        val again = pool.obtain()
        assertTrue(item === again)
        assertEquals(0, again.value)
    }
}

class InputTest {

    @Test
    fun multiplexerStopsAtFirstConsumer() {
        var first = 0
        var second = 0
        val multiplexer = InputMultiplexer(
            object : InputAdapter() {
                override fun keyDown(keyCode: Int): Boolean {
                    first++
                    return true
                }
            },
            object : InputAdapter() {
                override fun keyDown(keyCode: Int): Boolean {
                    second++
                    return true
                }
            },
        )
        assertTrue(multiplexer.keyDown(Keys.A))
        assertEquals(1, first)
        assertEquals(0, second)
    }

    @Test
    fun gestureTap() {
        var taps = 0
        val detector = GestureDetector(
            object : GestureAdapter() {
                override fun tap(x: Float, y: Float, count: Int): Boolean {
                    taps = count
                    return true
                }
            },
        )
        detector.touchDown(10, 10, 0)
        detector.touchUp(10, 10, 0)
        assertEquals(1, taps)
    }

    @Test
    fun gesturePan() {
        var pans = 0
        val detector = GestureDetector(
            object : GestureAdapter() {
                override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
                    pans++
                    return true
                }
            },
            tapSlop = 5f,
        )
        detector.touchDown(0, 0, 0)
        detector.update(0.016f)
        detector.touchDragged(20, 0, 0)
        assertEquals(1, pans)
    }

    @Test
    fun gestureLongPress() {
        var presses = 0
        val detector = GestureDetector(
            object : GestureAdapter() {
                override fun longPress(x: Float, y: Float): Boolean {
                    presses++
                    return true
                }
            },
            longPressSeconds = 0.2f,
        )
        detector.touchDown(4, 4, 0)
        detector.update(0.25f)
        assertEquals(1, presses)
    }
}

class ScreenPulseTest {

    @Test
    fun setScreenReceivesUpdateAndRender() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Letterbox(800f, 480f)),
        )
        var updates = 0
        var renders = 0
        val screen = object : ScreenAdapter() {
            override fun update(deltaSeconds: Float) {
                updates++
            }

            override fun render(drawContext: dungeonpulse.ca.pulse.gfx.DrawContext) {
                renders++
            }
        }
        pulse.setScreen(screen)
        pulse.update(0.016f)
        pulse.render(RecordingDrawContext())
        assertEquals(1, updates)
        assertEquals(1, renders)
    }

    @Test
    fun setScreenSkipsStageUpdate() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Letterbox(800f, 480f)),
        )
        val stage = dungeonpulse.ca.pulse.world.Stage()
        val node = dungeonpulse.ca.pulse.world.Node()
        stage.attach(node)
        node.addUpdater(dungeonpulse.ca.pulse.phys.Velocity(node).also { it.setVelocity(100f, 0f) })
        pulse.stage = stage
        pulse.setScreen(object : ScreenAdapter() {})
        pulse.update(0.5f)
        assertEquals(0f, node.x, 0f)
    }

    @Test
    fun handlePointerHitsScreenNotStage() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Stretch(800f, 480f)),
        )
        pulse.resize(800, 480)
        var screenHits = 0
        var stageHits = 0
        val stage = dungeonpulse.ca.pulse.world.Stage()
        stage.onStagePointer = {
            stageHits++
            true
        }
        pulse.stage = stage
        pulse.setScreen(
            object : ScreenAdapter() {
                override fun handlePointer(pointer: Pointer): Boolean {
                    screenHits++
                    return true
                }
            },
        )
        assertTrue(pulse.handlePointer(Pointer(0, 10f, 10f, Pointer.Kind.Down)))
        assertEquals(1, screenHits)
        assertEquals(0, stageHits)
    }

    @Test
    fun handlePointerMapsStageToWorld() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Stretch(800f, 480f)),
        )
        pulse.resize(800, 480)
        var worldX = -1f
        val stage = dungeonpulse.ca.pulse.world.Stage()
        stage.onStagePointer = { pointer ->
            worldX = pointer.x
            true
        }
        pulse.stage = stage
        assertTrue(pulse.handlePointer(Pointer(0, 400f, 240f, Pointer.Kind.Down)))
        assertEquals(400f, worldX, 0.5f)
    }

    @Test
    fun overlayConsumesBeforeScreen() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Stretch(800f, 480f)),
        )
        pulse.resize(800, 480)
        var overlayHits = 0
        var screenHits = 0
        val overlay = dungeonpulse.ca.pulse.world.Overlay()
        overlay.addHotspot(
            dungeonpulse.ca.pulse.input.BoundingBoxHotspot(
                dungeonpulse.ca.pulse.math.BoundingBox(0f, 0f, 40f, 40f),
            ) { pointer ->
                if (pointer.kind == Pointer.Kind.Down) {
                    overlayHits++
                    true
                } else {
                    false
                }
            },
        )
        camera.overlay = overlay
        pulse.setScreen(
            object : ScreenAdapter() {
                override fun handlePointer(pointer: Pointer): Boolean {
                    screenHits++
                    return true
                }
            },
        )
        assertTrue(pulse.handlePointer(Pointer(0, 10f, 10f, Pointer.Kind.Down)))
        assertEquals(1, overlayHits)
        assertEquals(0, screenHits)
    }

    @Test
    fun overlayHitsLetterboxedWorldHotspot() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Letterbox(800f, 480f)),
        )
        pulse.resize(1920, 1080)
        var overlayHits = 0
        val overlay = dungeonpulse.ca.pulse.world.Overlay()
        overlay.addHotspot(
            dungeonpulse.ca.pulse.input.BoundingBoxHotspot(
                dungeonpulse.ca.pulse.math.BoundingBox(10f, 10f, 40f, 40f),
            ) { pointer ->
                if (pointer.kind == Pointer.Kind.Down) {
                    overlayHits++
                    true
                } else {
                    false
                }
            },
        )
        camera.overlay = overlay
        val surface = camera.worldToSurface(20f, 20f)
        assertTrue(pulse.handlePointer(Pointer(0, surface.x, surface.y, Pointer.Kind.Down)))
        assertEquals(1, overlayHits)
        overlayHits = 0
        assertFalse(pulse.handlePointer(Pointer(0, 20f, 20f, Pointer.Kind.Down)))
        assertEquals(0, overlayHits)
    }

    @Test
    fun handleScreenTouchHitsInput() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Stretch(800f, 480f)),
        )
        var downs = 0
        pulse.input.add(object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                downs++
                return true
            }
        })
        assertTrue(pulse.handleScreenTouch(4f, 8f, 0, Pointer.Kind.Down))
        assertEquals(1, downs)
    }

    @Test
    fun disposeClearsAssets() {
        val camera = Camera(0f, 0f, 800f, 480f)
        val pulse = Pulse(
            PulseSettings(camera = camera, resolutionFit = ResolutionFit.Stretch(800f, 480f)),
        )
        var disposed = false
        pulse.assets.put("batch", object : Disposable {
            override fun dispose() {
                disposed = true
            }
        })
        pulse.dispose()
        assertTrue(disposed)
        assertEquals(0, pulse.assets.size)
        assertEquals(null, pulse.stage)
        assertEquals(null, pulse.screen)
    }
}

class SpriteBatchTest {

    @Test
    fun flushWritesRectangles() {
        val batch = SpriteBatch()
        val draw = RecordingDrawContext()
        batch.begin()
        batch.draw(1f, 2f, 3f, 4f)
        batch.end(draw)
        assertEquals(1, batch.lastFlushCount)
        assertTrue(draw.commands.any { it.startsWith("rectangle(1.0,2.0,3.0,4.0)") })
    }

    @Test
    fun rotatedDrawPushesTransform() {
        val batch = SpriteBatch()
        val draw = RecordingDrawContext()
        batch.begin()
        batch.draw(null, 10f, 20f, 5f, 5f, 8f, 8f, 1f, 1f, 45f)
        batch.end(draw)
        assertEquals(45f, batch.lastRotation, 0f)
        assertTrue(draw.commands.contains("push"))
        assertTrue(draw.commands.contains("apply"))
        assertTrue(draw.commands.contains("pop"))
        assertTrue(draw.commands.any { it.startsWith("rectangle(0.0,0.0,8.0,8.0)") })
    }

    @Test
    fun ninePatchDrawsNineQuads() {
        val atlas = TextureAtlas(32, 32)
        val region = atlas.region(0, 0, 32, 32)
        val patch = NinePatch(region, 4, 4, 4, 4)
        val batch = SpriteBatch()
        batch.begin()
        patch.draw(batch, 0f, 0f, 40f, 40f)
        val draw = RecordingDrawContext()
        batch.end(draw)
        assertEquals(9, batch.lastFlushCount)
    }

    @Test
    fun bitmapFontMeasuresAndDraws() {
        val atlas = TextureAtlas(32, 16)
        val glyph = atlas.region(0, 0, 8, 8)
        val font = BitmapFont(mapOf('A' to glyph, 'B' to glyph), lineHeight = 10f, extraSpacing = 2f)
        val size = font.measure("AB")
        assertEquals(18f, size.x, 0f)
        assertEquals(10f, size.y, 0f)
        val batch = SpriteBatch()
        batch.begin()
        font.draw(batch, "AB", 0f, 0f)
        batch.end(RecordingDrawContext())
        assertEquals(2, batch.lastFlushCount)
    }

    @Test
    fun textNodeDrawsWithoutGpuAtlas() {
        val atlas = TextureAtlas(32, 16)
        val glyph = atlas.region(0, 0, 8, 8)
        val font = BitmapFont(mapOf('A' to glyph), lineHeight = 8f)
        val node = dungeonpulse.ca.pulse.gfx.TextNode(font, "A")
        val draw = RecordingDrawContext()
        node.render(draw, Camera(0f, 0f, 32f, 32f))
        assertTrue(draw.commands.any { it.startsWith("rectangle") })
    }

    @Test
    fun strokeTextNodeDrawsOutlineThenFill() {
        val atlas = TextureAtlas(32, 16)
        val glyph = atlas.region(0, 0, 8, 8)
        val font = BitmapFont(mapOf('A' to glyph), lineHeight = 8f)
        val node = dungeonpulse.ca.pulse.gfx.StrokeTextNode(font, "A", radius = 1f)
        val draw = RecordingDrawContext()
        node.render(draw, Camera(0f, 0f, 32f, 32f))
        val quads = draw.commands.count { it.startsWith("rectangle") }
        assertEquals(5, quads)
    }
}

class GpuTextureCompressedTest {

    @Test
    fun setCompressedDropsRgbaPayload() {
        val pixels = java.nio.ByteBuffer.allocateDirect(16)
        val texture = dungeonpulse.ca.pulse.gfx.GpuTexture(2, 2, 2, 2, pixels)
        texture.setCompressed(byteArrayOf(1, 2, 3, 4), 0x9274)
        org.junit.Assert.assertNull(texture.rgba)
        assertEquals(0x9274, texture.compressedFormat)
        assertEquals(4, texture.compressed!!.size)
    }
}

class RecordingShapeTest {

    @Test
    fun circleAndStrokeRectAreRecorded() {
        val draw = RecordingDrawContext()
        draw.fillCircle(5f, 6f, 7f, 12)
        draw.strokeRectangle(0f, 0f, 10f, 8f, 2f)
        assertEquals("circle(5.0,6.0,7.0,12)", draw.commands[0])
        assertEquals("strokeRect(0.0,0.0,10.0,8.0,2.0)", draw.commands[1])
    }
}

class TextureAtlasGpuTest {

    @Test
    fun regionKeepsAtlasAndContentSize() {
        val atlas = TextureAtlas(256, 128, contentWidth = 200, contentHeight = 96)
        val region = atlas.region(0, 0, 50, 32)
        assertEquals(atlas, region.atlas)
        assertEquals(200, atlas.contentWidth)
        val frames = atlas.tiles(50, 32, columns = 4, rows = 3)
        assertEquals(12, frames.size)
    }

    @Test
    fun spriteFallsBackToRectangleWithoutGpu() {
        val atlas = TextureAtlas(32, 32)
        val sprite = dungeonpulse.ca.pulse.gfx.Sprite(atlas, atlas.region(0, 0, 32, 32))
        val draw = RecordingDrawContext()
        sprite.render(draw, Camera(0f, 0f, 32f, 32f))
        assertTrue(draw.commands.any { it.startsWith("rectangle") })
    }
}

class AssetStoreTest {

    @Test
    fun putGetUnload() {
        val store = AssetStore()
        store.put("n", 7)
        assertEquals(7, store.get<Int>("n"))
        store.unload("n")
        assertFalse(store.contains("n"))
    }
}

class FrameClockSmoothingTest {

    @Test
    fun smoothingBlendsDeltas() {
        val clock = FrameClock(maxDeltaSeconds = 0.25f, smoothing = 0.5f)
        clock.advance(0L)
        val first = clock.advance(100_000_000L)
        assertEquals(0.1f, first, 0.0001f)
        val second = clock.advance(150_000_000L)
        assertTrue(second < 0.1f)
        assertTrue(second > 0.05f)
    }
}

class KeysTest {

    @Test
    fun namesLetters() {
        assertEquals("A", Keys.name(Keys.A))
        assertEquals("ENTER", Keys.name(Keys.ENTER))
    }
}

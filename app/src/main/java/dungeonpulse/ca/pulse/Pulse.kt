/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse

import dungeonpulse.ca.pulse.asset.AssetStore
import dungeonpulse.ca.pulse.audio.Mixer
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.TextureBank
import dungeonpulse.ca.pulse.input.InputMultiplexer
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.log.Logger
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.loop.FrameClock
import dungeonpulse.ca.pulse.screen.GameScreen
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.view.Viewport
import dungeonpulse.ca.pulse.world.Stage

/**
 * Pulse is an original 2D runtime: clock, camera, stage or screens, input, audio, assets,
 * tiles, pathfinding, arcade physics, and a GLES 2 batcher.
 *
 * Use this as the single object the Android host ticks each frame. Build it from [PulseSettings],
 * attach a [Stage] **or** swap [GameScreen]s with [setScreen] (a screen replaces stage update/render).
 * [PulseActivity] already calls [start], [advance], [render], and [dispose].
 *
 * Overlay HUD lives in camera world units. Pointers from the surface are remapped with
 * [Camera.surfaceToWorld] before overlay and stage hit-testing. The engine README is
 * `app/src/main/java/dungeonpulse/ca/pulse/README.md`.
 *
 * Typical use:
 * ```
 * val pulse = Pulse(
 *     PulseSettings(
 *         camera = Camera(0f, 0f, 800f, 480f),
 *         resolutionFit = ResolutionFit.Letterbox(800f, 480f),
 *     ),
 * )
 * pulse.stage = Stage().also { it += Rectangle(32f, 32f) }
 * pulse.start()
 * pulse.advance(System.nanoTime())
 * pulse.render(drawContext)
 * ```
 *
 * @param settings camera, resolution mapping, and loop policy
 */
class Pulse(
    val settings: PulseSettings,
) : Disposable {
    /** View into the world. Same instance as [PulseSettings.camera]. */
    val camera: Camera = settings.camera

    /** Optional libGDX-style viewport; when set, [resize] uses it instead of [PulseSettings.resolutionFit]. */
    val viewport: Viewport? = settings.viewport

    /** Master audio bus. */
    val mixer: Mixer = Mixer()

    /** Named assets released by [dispose]. */
    val assets: AssetStore = AssetStore()

    /** GPU images uploaded on the render thread. */
    val textures: TextureBank = TextureBank()

    /** Keyboard and surface-pixel touch processors. */
    val input: InputMultiplexer = InputMultiplexer()

    /** Engine logger. */
    val logger: Logger = Logger("Pulse")

    /** Converts wall-clock nanos into simulation deltas. */
    val clock: FrameClock = FrameClock()

    private val systems = mutableListOf<Updatable>()
    private val systemsSnapshot = ArrayList<Updatable>()
    private var fpsWindowSeconds: Float = 0f
    private var fpsFrames: Int = 0

    /** Root playable world, or null before it is assigned. */
    var stage: Stage? = null

    /** Active full-screen state, or null when only [stage] is used. */
    var screen: GameScreen? = null
        private set

    /** Last known GL surface width in pixels. */
    var surfaceWidth: Int = 1
        private set

    /** Last known GL surface height in pixels. */
    var surfaceHeight: Int = 1
        private set

    /** Total simulation seconds since [start], not including paused time. */
    var elapsedSeconds: Float = 0f
        private set

    /** Last simulation delta consumed by [update]. */
    var lastDeltaSeconds: Float = 0f
        private set

    /** Rendered frames in the last completed one-second window. */
    var framesPerSecond: Int = 0
        private set

    /** True between [start] and [pause]. */
    var isRunning: Boolean = false
        private set

    /**
     * Blend 0..1 between the last completed [FixedStep] tick and the next, for interpolated
     * drawing. Variable and limit steppers report 1.
     */
    val interpolationAlpha: Float
        get() = (settings.stepper as? FixedStep)?.alpha ?: 1f

    /**
     * Makes [next] the active screen. The previous screen is hidden but not disposed.
     *
     * @param next screen to show, or null to return to [stage]-only rendering
     */
    fun setScreen(next: GameScreen?) {
        screen?.hide()
        screen = next
        next?.show()
        next?.resize(surfaceWidth, surfaceHeight)
    }

    /**
     * Registers a global system that updates every frame, independent of the stage graph.
     *
     * @param system updater to add
     */
    fun addSystem(system: Updatable) {
        systems.add(system)
    }

    /**
     * Unregisters a global system.
     *
     * @param system updater to remove
     */
    fun removeSystem(system: Updatable) {
        systems.remove(system)
    }

    /**
     * Records the surface size and maps it onto the camera viewport.
     *
     * @param width surface width in pixels
     * @param height surface height in pixels
     */
    fun resize(width: Int, height: Int) {
        surfaceWidth = width.coerceAtLeast(1)
        surfaceHeight = height.coerceAtLeast(1)
        val activeViewport = viewport
        if (activeViewport != null) {
            activeViewport.apply(surfaceWidth, surfaceHeight)
        } else {
            val view = settings.resolutionFit.viewport(surfaceWidth, surfaceHeight)
            camera.surfaceX = view.x.toInt()
            camera.surfaceY = view.y.toInt()
            camera.surfaceWidth = view.width.toInt().coerceAtLeast(1)
            camera.surfaceHeight = view.height.toInt().coerceAtLeast(1)
        }
        screen?.resize(surfaceWidth, surfaceHeight)
    }

    /** Starts the clock and allows [advance] to run simulation. */
    fun start() {
        isRunning = true
        clock.reset()
    }

    /** Stops simulation; [advance] becomes a no-op until the next [start]. */
    fun pause() {
        isRunning = false
    }

    /**
     * Advances simulation using wall-clock time.
     *
     * @param nowNanos current `System.nanoTime()` sample
     */
    fun advance(nowNanos: Long) {
        if (!isRunning) return
        val deltaSeconds = clock.advance(nowNanos)
        settings.stepper.consume(deltaSeconds) { step -> update(step) }
    }

    /**
     * Advances simulation by an explicit delta. Useful in tests.
     *
     * @param deltaSeconds seconds to simulate
     */
    fun update(deltaSeconds: Float) {
        lastDeltaSeconds = deltaSeconds
        elapsedSeconds += deltaSeconds
        fpsWindowSeconds += deltaSeconds
        input.update(deltaSeconds)
        systemsSnapshot.clear()
        systemsSnapshot.addAll(systems)
        for (system in systemsSnapshot) {
            system.update(deltaSeconds)
        }
        camera.update(deltaSeconds)
        val activeScreen = screen
        if (activeScreen != null) {
            activeScreen.update(deltaSeconds)
        } else {
            stage?.update(deltaSeconds)
        }
    }

    /**
     * Draws the active [screen], or the [stage] and then the camera overlay.
     *
     * @param drawContext destination surface
     */
    fun render(drawContext: DrawContext) {
        fpsFrames++
        if (fpsWindowSeconds >= 1f) {
            framesPerSecond = fpsFrames
            fpsFrames = 0
            fpsWindowSeconds -= 1f
        }
        val activeScreen = screen
        if (activeScreen != null) {
            activeScreen.render(drawContext)
        } else {
            stage?.render(drawContext, camera)
        }
        camera.overlay?.render(drawContext, camera)
    }

    /**
     * Sends a surface-pixel pointer to the overlay in camera world units, then the active
     * [screen] in surface pixels, then the [stage] in world space.
     *
     * Overlay is drawn with the world camera, so HUD hotspots (joysticks, pause) live in the
     * visible camera rectangle and must be hit-tested after [Camera.surfaceToWorld].
     *
     * @param pointer event in surface pixels
     * @return true when a listener consumed the event
     */
    fun handlePointer(pointer: Pointer): Boolean {
        val overlay = camera.overlay
        if (overlay != null) {
            val world = camera.surfaceToWorld(pointer.x, pointer.y)
            if (overlay.handlePointer(Pointer(pointer.id, world.x, world.y, pointer.kind))) return true
        }
        val activeScreen = screen
        if (activeScreen != null) return activeScreen.handlePointer(pointer)
        val world = camera.surfaceToWorld(pointer.x, pointer.y)
        return stage?.handlePointer(Pointer(pointer.id, world.x, world.y, pointer.kind)) ?: false
    }

    /**
     * Forwards a surface-pixel touch to [input]. When consumed, the stage is not notified.
     *
     * @param screenX surface X in pixels
     * @param screenY surface Y in pixels
     * @param pointerId Android pointer id
     * @param kind event kind
     * @return true when an [dungeonpulse.ca.pulse.input.InputProcessor] consumed the event
     */
    fun handleScreenTouch(screenX: Float, screenY: Float, pointerId: Int, kind: Pointer.Kind): Boolean {
        val x = screenX.toInt()
        val y = screenY.toInt()
        return when (kind) {
            Pointer.Kind.Down -> input.touchDown(x, y, pointerId)
            Pointer.Kind.Move -> input.touchDragged(x, y, pointerId)
            Pointer.Kind.Up -> input.touchUp(x, y, pointerId)
            Pointer.Kind.Cancel -> input.touchUp(x, y, pointerId)
        }
    }

    /**
     * Forwards a hardware key to [input].
     *
     * @param keyCode [dungeonpulse.ca.pulse.input.Keys] constant
     * @param isDown true on press
     * @param character typed character, or `0` when none
     * @return true when consumed
     */
    fun handleKey(keyCode: Int, isDown: Boolean, character: Char = 0.toChar()): Boolean {
        val consumed = if (isDown) input.keyDown(keyCode) else input.keyUp(keyCode)
        if (isDown && character != 0.toChar() && input.keyTyped(character)) return true
        return consumed
    }

    /**
     * Forwards a mouse-wheel or trackpad scroll to [input].
     *
     * @param amountX horizontal scroll
     * @param amountY vertical scroll
     * @return true when consumed
     */
    fun handleScroll(amountX: Float, amountY: Float): Boolean = input.scrolled(amountX, amountY)

    override fun dispose() {
        screen?.hide()
        screen?.dispose()
        screen = null
        stage = null
        systems.clear()
        systemsSnapshot.clear()
        input.clear()
        assets.dispose()
        textures.dispose()
        mixer.dispose()
        isRunning = false
    }
}

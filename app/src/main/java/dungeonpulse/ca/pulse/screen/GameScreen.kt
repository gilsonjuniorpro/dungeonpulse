/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.screen

import dungeonpulse.ca.pulse.Disposable
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.input.Pointer

/**
 * One full-screen state of the game (title, match, results).
 *
 * Implement this when the game is a stack of modes instead of a single [dungeonpulse.ca.pulse.world.Stage].
 * [dungeonpulse.ca.pulse.Pulse.setScreen] calls [show] / [hide] / [resize]. While a screen is set, Pulse updates,
 * renders, and routes pointers to the screen instead of [dungeonpulse.ca.pulse.Pulse.stage]. Extend [ScreenAdapter]
 * to skip unused callbacks.
 *
 * Typical use:
 * ```
 * class MatchScreen : ScreenAdapter() {
 *     override fun update(deltaSeconds: Float) { stage.update(deltaSeconds) }
 *     override fun render(drawContext: DrawContext) { stage.render(drawContext, camera) }
 * }
 * pulse.setScreen(MatchScreen())
 * ```
 */
interface GameScreen : Disposable {
    /** Called when this screen becomes the active one. */
    fun show()

    /** Called when another screen replaces this one. */
    fun hide()

    /** Called when the activity pauses. */
    fun pause()

    /** Called when the activity resumes. */
    fun resume()

    /**
     * Called when the surface size changes.
     *
     * @param surfaceWidth width in pixels
     * @param surfaceHeight height in pixels
     */
    fun resize(surfaceWidth: Int, surfaceHeight: Int)

    /**
     * Advances this screen's simulation.
     *
     * @param deltaSeconds elapsed simulation seconds
     */
    fun update(deltaSeconds: Float)

    /**
     * Draws this screen.
     *
     * @param drawContext destination surface
     */
    fun render(drawContext: DrawContext)

    /**
     * Receives a pointer in surface pixels after the camera overlay.
     *
     * @param pointer event in surface space
     * @return true when consumed
     */
    fun handlePointer(pointer: Pointer): Boolean = false
}

/**
 * [GameScreen] with empty defaults so games only override what they need.
 *
 * Typical use:
 * ```
 * pulse.setScreen(object : ScreenAdapter() {
 *     override fun update(deltaSeconds: Float) { /* ... */ }
 *     override fun render(drawContext: DrawContext) { /* ... */ }
 * })
 * ```
 */
open class ScreenAdapter : GameScreen {
    override fun show() = Unit

    override fun hide() = Unit

    override fun pause() = Unit

    override fun resume() = Unit

    override fun resize(surfaceWidth: Int, surfaceHeight: Int) = Unit

    override fun update(deltaSeconds: Float) = Unit

    override fun render(drawContext: DrawContext) = Unit

    override fun handlePointer(pointer: Pointer): Boolean = false

    override fun dispose() = Unit
}

/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.input

/**
 * Receives keyboard, pointer, and scroll events in surface pixels.
 *
 * Add implementations to [Pulse.input]. Return true to consume the event so later processors
 * and the stage do not see it. Extend [InputAdapter] instead of implementing every method.
 *
 * Typical use:
 * ```
 * pulse.input.add(object : InputAdapter() {
 *     override fun keyDown(keyCode: Int): Boolean {
 *         if (keyCode == Keys.SPACE) { fire(); return true }
 *         return false
 *     }
 * })
 * ```
 */
interface InputProcessor {
    /**
     * Called when a key is pressed.
     *
     * @param keyCode [Keys] constant
     * @return true when consumed
     */
    fun keyDown(keyCode: Int): Boolean = false

    /**
     * Called when a key is released.
     *
     * @param keyCode [Keys] constant
     * @return true when consumed
     */
    fun keyUp(keyCode: Int): Boolean = false

    /**
     * Called when a printable character is typed.
     *
     * @param character typed character
     * @return true when consumed
     */
    fun keyTyped(character: Char): Boolean = false

    /**
     * Called when a pointer is pressed.
     *
     * @param screenX surface X in pixels
     * @param screenY surface Y in pixels
     * @param pointer Android pointer id
     * @param button mouse button, 0 for touch
     * @return true when consumed
     */
    fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int = 0): Boolean = false

    /**
     * Called when a pointer is released.
     *
     * @param screenX surface X in pixels
     * @param screenY surface Y in pixels
     * @param pointer Android pointer id
     * @param button mouse button, 0 for touch
     * @return true when consumed
     */
    fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int = 0): Boolean = false

    /**
     * Called when a pointer moves while down.
     *
     * @param screenX surface X in pixels
     * @param screenY surface Y in pixels
     * @param pointer Android pointer id
     * @return true when consumed
     */
    fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean = false

    /**
     * Called when the cursor moves with no button down.
     *
     * @param screenX surface X in pixels
     * @param screenY surface Y in pixels
     * @return true when consumed
     */
    fun mouseMoved(screenX: Int, screenY: Int): Boolean = false

    /**
     * Called when the mouse wheel or trackpad scrolls.
     *
     * @param amountX horizontal scroll
     * @param amountY vertical scroll
     * @return true when consumed
     */
    fun scrolled(amountX: Float, amountY: Float): Boolean = false

    /**
     * Optional per-frame tick, used by [GestureDetector] for long-press.
     *
     * @param deltaSeconds elapsed simulation seconds
     */
    fun update(deltaSeconds: Float) = Unit
}

/**
 * [InputProcessor] with empty defaults, so games only override what they need.
 *
 * Typical use: `pulse.input.add(object : InputAdapter() { override fun keyDown(...) = ... })`.
 */
open class InputAdapter : InputProcessor

/**
 * Forwards events to a list of [InputProcessor]s until one consumes them.
 *
 * [Pulse.input] is already a multiplexer. Add a [GestureDetector] first if gestures should
 * win over gameplay keys.
 *
 * Typical use:
 * ```
 * pulse.input.add(GestureDetector(listener))
 * pulse.input.add(pauseKeys)
 * ```
 *
 * @param processors initial processors, first has highest priority
 */
class InputMultiplexer(
    vararg processors: InputProcessor,
) : InputProcessor {
    private val processors = processors.toMutableList()

    /**
     * Appends [processor] at the end of the list (lowest priority).
     *
     * @param processor processor to add
     */
    fun add(processor: InputProcessor) {
        processors += processor
    }

    /**
     * Inserts [processor] at [index].
     *
     * @param index list index, 0 is highest priority
     * @param processor processor to add
     */
    fun add(index: Int, processor: InputProcessor) {
        processors.add(index, processor)
    }

    /**
     * Removes [processor] if present.
     *
     * @param processor processor to remove
     */
    fun remove(processor: InputProcessor) {
        processors.remove(processor)
    }

    /** Drops every processor. */
    fun clear() {
        processors.clear()
    }

    /** How many processors are registered. */
    val size: Int get() = processors.size

    override fun keyDown(keyCode: Int): Boolean = dispatch { it.keyDown(keyCode) }

    override fun keyUp(keyCode: Int): Boolean = dispatch { it.keyUp(keyCode) }

    override fun keyTyped(character: Char): Boolean = dispatch { it.keyTyped(character) }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean =
        dispatch { it.touchDown(screenX, screenY, pointer, button) }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean =
        dispatch { it.touchUp(screenX, screenY, pointer, button) }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean =
        dispatch { it.touchDragged(screenX, screenY, pointer) }

    override fun mouseMoved(screenX: Int, screenY: Int): Boolean =
        dispatch { it.mouseMoved(screenX, screenY) }

    override fun scrolled(amountX: Float, amountY: Float): Boolean =
        dispatch { it.scrolled(amountX, amountY) }

    override fun update(deltaSeconds: Float) {
        val snapshot = processors.toTypedArray()
        for (processor in snapshot) {
            processor.update(deltaSeconds)
        }
    }

    /**
     * Runs [block] on each processor until one returns true.
     *
     * @param block processor callback
     */
    private inline fun dispatch(block: (InputProcessor) -> Boolean): Boolean {
        for (processor in processors) {
            if (block(processor)) return true
        }
        return false
    }
}

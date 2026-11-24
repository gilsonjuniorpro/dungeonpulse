/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.input.Hotspot
import dungeonpulse.ca.pulse.input.Pointer
import dungeonpulse.ca.pulse.view.Camera

/**
 * Root of a playable world: background, node graph, pointer hotspots, and an optional modal child.
 *
 * Assign this to [Pulse.stage] when the game is not screen-driven. Register joysticks and buttons
 * with [addHotspot]. Open a pause menu with [showModal]; while it is open, the parent can skip
 * update, render, and input depending on the `isModalBlocking*` flags.
 *
 * Typical use:
 * ```
 * val stage = Stage()
 * stage.background = ColorBackground(RgbaColor.black())
 * stage += ship
 * stage.addHotspot(Joystick(80f, 400f, 60f, onMove = { ax, ay -> steer(ax, ay) }))
 * pulse.stage = stage
 * ```
 */
open class Stage : Node() {
    /** Backdrop drawn before the node graph. */
    var background: Background? = null

    /** Modal child stage, or null when none is open. */
    var modal: Stage? = null
        private set

    /** When true, the parent graph is not drawn while a modal is open. */
    var isModalBlockingRender: Boolean = true

    /** When true, the parent graph is not updated while a modal is open. */
    var isModalBlockingUpdate: Boolean = true

    /** When true, pointer events never reach the parent while a modal is open. */
    var isModalBlockingPointer: Boolean = true

    /** Called when no hotspot consumed the pointer. Return true to mark it handled. */
    var onStagePointer: ((Pointer) -> Boolean)? = null

    private val hotspots = mutableListOf<Hotspot>()
    private val capturedPointers = mutableMapOf<Int, Hotspot>()

    /**
     * Registers a pointer region. Later hotspots sit above earlier ones.
     *
     * @param hotspot region to test
     */
    fun addHotspot(hotspot: Hotspot) {
        hotspots.add(hotspot)
    }

    /**
     * Unregisters [hotspot] and drops any captured pointer bound to it.
     *
     * @param hotspot region to remove
     */
    fun removeHotspot(hotspot: Hotspot) {
        hotspots.remove(hotspot)
        capturedPointers.entries.removeAll { it.value === hotspot }
    }

    /**
     * Opens [child] as a modal overlay.
     *
     * @param child stage to show
     * @param blockRender whether the parent should stop drawing
     * @param blockUpdate whether the parent should stop updating
     * @param blockPointer whether the parent should stop receiving pointers
     */
    fun openModal(
        child: Stage,
        blockRender: Boolean = true,
        blockUpdate: Boolean = true,
        blockPointer: Boolean = true,
    ) {
        modal = child
        isModalBlockingRender = blockRender
        isModalBlockingUpdate = blockUpdate
        isModalBlockingPointer = blockPointer
    }

    /** Closes the current modal, if any. */
    fun closeModal() {
        modal = null
    }

    override fun update(deltaSeconds: Float) {
        if (modal == null || !isModalBlockingUpdate) {
            background?.update(deltaSeconds)
            super.update(deltaSeconds)
        }
        modal?.update(deltaSeconds)
    }

    override fun render(drawContext: DrawContext, camera: Camera) {
        if (modal == null || !isModalBlockingRender) {
            background?.render(drawContext, camera)
            super.render(drawContext, camera)
        }
        modal?.render(drawContext, camera)
    }

    /**
     * Routes a pointer event to the modal, then hotspots, then [onStagePointer].
     *
     * @param pointer event in world (or overlay) space
     * @return true when a listener consumed the event
     */
    fun handlePointer(pointer: Pointer): Boolean {
        val child = modal
        if (child != null) {
            val handled = child.handlePointer(pointer)
            if (handled || isModalBlockingPointer) return true
        }
        when (pointer.kind) {
            Pointer.Kind.Down -> {
                for (index in hotspots.indices.reversed()) {
                    val hotspot = hotspots[index]
                    if (hotspot.contains(pointer.x, pointer.y) && hotspot.onPointer(pointer)) {
                        capturedPointers[pointer.id] = hotspot
                        return true
                    }
                }
            }
            Pointer.Kind.Move, Pointer.Kind.Up, Pointer.Kind.Cancel -> {
                val bound = capturedPointers[pointer.id]
                if (bound != null) {
                    val handled = bound.onPointer(pointer)
                    if (pointer.kind != Pointer.Kind.Move) capturedPointers.remove(pointer.id)
                    return handled
                }
            }
        }
        return onStagePointer?.invoke(pointer) ?: false
    }
}

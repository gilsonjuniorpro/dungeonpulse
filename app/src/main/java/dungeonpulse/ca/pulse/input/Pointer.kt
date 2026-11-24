/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.input

/**
 * One pointer sample in world or overlay space.
 *
 * [PulseView] builds this from a [android.view.MotionEvent] after converting pixels with
 * [dungeonpulse.ca.pulse.view.Camera.surfaceToWorld]. Stages and [Hotspot]s receive it via
 * [dungeonpulse.ca.pulse.world.Stage.handlePointer].
 *
 * Typical use:
 * ```
 * stage.onStagePointer = { pointer ->
 *     if (pointer.kind == Pointer.Kind.Down) fireAt(pointer.x, pointer.y)
 *     true
 * }
 * ```
 *
 * @property id Android pointer id
 * @property x X in the space of the receiving stage
 * @property y Y in the space of the receiving stage
 * @property kind down, move, up, or cancel
 */
data class Pointer(
    val id: Int,
    val x: Float,
    val y: Float,
    val kind: Kind,
) {
    /** Phase of a pointer gesture. */
    enum class Kind {
        /** Finger or cursor pressed. */
        Down,

        /** Pointer moved while down. */
        Move,

        /** Pointer released. */
        Up,

        /** Gesture cancelled by the system. */
        Cancel,
    }
}

/**
 * Something that can receive a [Pointer] and return whether it consumed it.
 *
 * Used by [Hotspot] and custom stage handlers. Return `true` to stop the event.
 */
fun interface PointerSink {
    /**
     * Handles [pointer].
     *
     * @param pointer event
     * @return true when the event is consumed
     */
    fun onPointer(pointer: Pointer): Boolean
}

/**
 * A region that can capture pointer traffic.
 *
 * Register with [dungeonpulse.ca.pulse.world.Stage.addHotspot]. Later hotspots sit above earlier ones.
 * Built-ins: [BoundingBoxHotspot], [Joystick], [TouchButton], [NodeHotspot].
 */
interface Hotspot : PointerSink {
    /**
     * Returns true when ([x], [y]) lies inside this region.
     *
     * @param x point X
     * @param y point Y
     */
    fun contains(x: Float, y: Float): Boolean
}

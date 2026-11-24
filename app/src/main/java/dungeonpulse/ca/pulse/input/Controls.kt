/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.input

import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Axis-aligned hotspot in world space.
 *
 * Use this for a clickable region that is not a node (a map tile, a debug rect).
 *
 * Typical use:
 * ```
 * stage.addHotspot(BoundingBoxHotspot(BoundingBox(0f, 0f, 64f, 64f)) { pointer ->
 *     pointer.kind == Pointer.Kind.Down
 * })
 * ```
 *
 * @param box clickable rectangle
 * @param sink listener that receives matching events
 */
class BoundingBoxHotspot(
    val box: BoundingBox,
    private val sink: PointerSink,
) : Hotspot {
    override fun contains(x: Float, y: Float): Boolean = box.contains(x, y)

    override fun onPointer(pointer: Pointer): Boolean = sink.onPointer(pointer)
}

/**
 * Virtual stick: dragging inside a radius produces a unit vector.
 *
 * Place it on an [dungeonpulse.ca.pulse.world.Overlay] and read [axisX]/[axisY] (or [onMove]) to steer.
 *
 * Typical use:
 * ```
 * val stick = Joystick(80f, 400f, 56f, onMove = { ax, ay -> ship.steer(ax, ay) })
 * overlay.addHotspot(stick)
 * ```
 *
 * @param centerX stick origin X
 * @param centerY stick origin Y
 * @param radius capture radius
 * @param onMove called with axis values from -1 to 1
 * @param onRelease called when the pointer lifts
 */
class Joystick(
    var centerX: Float,
    var centerY: Float,
    var radius: Float,
    var onMove: (axisX: Float, axisY: Float) -> Unit = { _, _ -> },
    var onRelease: () -> Unit = {},
) : Hotspot {
    var isActive: Boolean = false
        private set
    var axisX: Float = 0f
        private set
    var axisY: Float = 0f
        private set

    override fun contains(x: Float, y: Float): Boolean {
        val deltaX = x - centerX
        val deltaY = y - centerY
        return deltaX * deltaX + deltaY * deltaY <= radius * radius
    }

    override fun onPointer(pointer: Pointer): Boolean {
        when (pointer.kind) {
            Pointer.Kind.Down, Pointer.Kind.Move -> {
                isActive = true
                val deltaX = pointer.x - centerX
                val deltaY = pointer.y - centerY
                val length = sqrt(deltaX * deltaX + deltaY * deltaY)
                if (length > 0f) {
                    val clamped = length.coerceAtMost(radius)
                    axisX = deltaX / length * (clamped / radius)
                    axisY = deltaY / length * (clamped / radius)
                } else {
                    axisX = 0f
                    axisY = 0f
                }
                onMove(axisX, axisY)
            }
            Pointer.Kind.Up, Pointer.Kind.Cancel -> {
                isActive = false
                axisX = 0f
                axisY = 0f
                onRelease()
            }
        }
        return true
    }

    /** Angle of the current axis in degrees from +X toward +Y. */
    fun angleDegrees(): Float = Math.toDegrees(atan2(axisY.toDouble(), axisX.toDouble())).toFloat()
}

/**
 * Simple tap button.
 *
 * Typical use:
 * ```
 * overlay.addHotspot(TouchButton(BoundingBox(700f, 400f, 64f, 64f), onPress = { fire() }))
 * ```
 *
 * @param box clickable rectangle
 * @param onPress called on Down
 * @param onRelease called on Up or Cancel after a press
 */
class TouchButton(
    val box: BoundingBox,
    var onPress: () -> Unit = {},
    var onRelease: () -> Unit = {},
) : Hotspot {
    var isPressed: Boolean = false
        private set

    override fun contains(x: Float, y: Float): Boolean = box.contains(x, y)

    override fun onPointer(pointer: Pointer): Boolean {
        when (pointer.kind) {
            Pointer.Kind.Down -> {
                isPressed = true
                onPress()
            }
            Pointer.Kind.Up, Pointer.Kind.Cancel -> {
                if (isPressed) {
                    isPressed = false
                    onRelease()
                }
            }
            Pointer.Kind.Move -> Unit
        }
        return true
    }
}

/**
 * Hotspot bound to a node's world position and size.
 *
 * Use this when the hit box should follow a moving sprite. The origin is the node's world point.
 *
 * Typical use:
 * ```
 * stage.addHotspot(NodeHotspot(enemy, 32f, 32f) { pointer ->
 *     if (pointer.kind == Pointer.Kind.Down) select(enemy)
 *     true
 * })
 * ```
 *
 * @param node node whose origin is the top-left of the hit box
 * @param width hit width
 * @param height hit height
 * @param sink listener
 */
class NodeHotspot(
    val node: Node,
    var width: Float,
    var height: Float,
    private val sink: PointerSink,
) : Hotspot {
    override fun contains(x: Float, y: Float): Boolean {
        val origin = node.worldPoint()
        return x >= origin.x && x <= origin.x + width && y >= origin.y && y <= origin.y + height
    }

    override fun onPointer(pointer: Pointer): Boolean = sink.onPointer(pointer)
}

/**
 * Four-way digital pad (AndEngine DigitalOnScreenControl equivalent).
 *
 * @param centerX origin X
 * @param centerY origin Y
 * @param radius capture radius
 * @param onMove unit axis callback, (0,0) on release
 */
class DigitalPad(
    var centerX: Float,
    var centerY: Float,
    var radius: Float,
    var onMove: (Float, Float) -> Unit = { _, _ -> },
) : Hotspot {
    /** -1, 0, or 1. */
    var axisX: Float = 0f
        private set

    /** -1, 0, or 1. */
    var axisY: Float = 0f
        private set

    override fun contains(x: Float, y: Float): Boolean {
        val dx = x - centerX
        val dy = y - centerY
        return dx * dx + dy * dy <= radius * radius
    }

    override fun onPointer(pointer: Pointer): Boolean {
        if (pointer.kind == Pointer.Kind.Up || pointer.kind == Pointer.Kind.Cancel) {
            axisX = 0f
            axisY = 0f
            onMove(0f, 0f)
            return true
        }
        val dx = pointer.x - centerX
        val dy = pointer.y - centerY
        axisX = when {
            dx > radius * 0.33f -> 1f
            dx < -radius * 0.33f -> -1f
            else -> 0f
        }
        axisY = when {
            dy > radius * 0.33f -> 1f
            dy < -radius * 0.33f -> -1f
            else -> 0f
        }
        onMove(axisX, axisY)
        return true
    }
}

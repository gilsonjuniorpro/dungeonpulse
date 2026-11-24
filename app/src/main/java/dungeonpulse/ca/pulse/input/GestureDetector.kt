/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.input

import kotlin.math.sqrt

/**
 * Callbacks for tap, long-press, fling, pan, pinch, and zoom.
 *
 * Implement the gestures you care about; defaults return false. Extend [GestureAdapter]
 * and pass the instance to [GestureDetector].
 */
interface GestureListener {
    /**
     * Called on a quick press and release.
     *
     * @param x surface X
     * @param y surface Y
     * @param count consecutive tap count
     * @return true when consumed
     */
    fun tap(x: Float, y: Float, count: Int): Boolean = false

    /**
     * Called when a pointer is held still long enough.
     *
     * @param x surface X
     * @param y surface Y
     * @return true when consumed
     */
    fun longPress(x: Float, y: Float): Boolean = false

    /**
     * Called when a pointer is released with enough velocity.
     *
     * @param velocityX pixels per second in X
     * @param velocityY pixels per second in Y
     * @return true when consumed
     */
    fun fling(velocityX: Float, velocityY: Float): Boolean = false

    /**
     * Called while a pointer is dragged.
     *
     * @param x current surface X
     * @param y current surface Y
     * @param deltaX movement since the last pan
     * @param deltaY movement since the last pan
     * @return true when consumed
     */
    fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean = false

    /**
     * Called when a pan gesture ends.
     *
     * @param x surface X
     * @param y surface Y
     * @return true when consumed
     */
    fun panStop(x: Float, y: Float): Boolean = false

    /**
     * Called while two pointers pinch.
     *
     * @param initialFirst first pointer at pinch start
     * @param initialSecond second pointer at pinch start
     * @param first current first pointer
     * @param second current second pointer
     * @return true when consumed
     */
    fun pinch(
        initialFirst: Pointer,
        initialSecond: Pointer,
        first: Pointer,
        second: Pointer,
    ): Boolean = false

    /** Called when a pinch gesture ends. */
    fun pinchStop(): Boolean = false

    /**
     * Called while two pointers change distance.
     *
     * @param initialDistance distance at pinch start
     * @param distance current distance
     * @return true when consumed
     */
    fun zoom(initialDistance: Float, distance: Float): Boolean = false
}

/**
 * [GestureListener] with empty defaults.
 *
 * Typical use:
 * ```
 * object : GestureAdapter() {
 *     override fun tap(x: Float, y: Float, count: Int): Boolean { fire(); return true }
 * }
 * ```
 */
open class GestureAdapter : GestureListener

/**
 * Turns raw pointer events into tap, long-press, fling, pan, pinch, and zoom.
 *
 * Add it to [Pulse.input]. [Pulse.update] already calls [InputProcessor.update] so long-press
 * can fire without extra wiring.
 *
 * Typical use:
 * ```
 * pulse.input.add(GestureDetector(object : GestureAdapter() {
 *     override fun fling(velocityX: Float, velocityY: Float): Boolean {
 *         dash(velocityX, velocityY)
 *         return true
 *     }
 * }))
 * ```
 *
 * @param listener gesture callbacks
 * @param tapSlop maximum movement still counted as a tap, in pixels
 * @param tapMaxSeconds maximum press duration for a tap
 * @param longPressSeconds hold time before [GestureListener.longPress]
 * @param flingThreshold minimum release speed in pixels per second
 */
class GestureDetector(
    private val listener: GestureListener,
    var tapSlop: Float = 20f,
    var tapMaxSeconds: Float = 0.2f,
    var longPressSeconds: Float = 0.4f,
    var flingThreshold: Float = 400f,
) : InputAdapter() {
    private val pointers = HashMap<Int, TrackedPointer>()
    private var tapCount = 0
    private var lastTapSeconds = -1f
    private var elapsedSeconds = 0f
    private var isPanning = false
    private var isPinching = false
    private var longPressFired = false
    private var longPressPointer: TrackedPointer? = null
    private var pinchInitialFirst: Pointer? = null
    private var pinchInitialSecond: Pointer? = null
    private var pinchInitialDistance = 0f

    override fun update(deltaSeconds: Float) {
        elapsedSeconds += deltaSeconds
        val tracked = longPressPointer ?: return
        if (longPressFired || isPanning || isPinching) return
        if (elapsedSeconds - tracked.downSeconds >= longPressSeconds) {
            longPressFired = true
            listener.longPress(tracked.x, tracked.y)
        }
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val tracked = TrackedPointer(
            id = pointer,
            x = screenX.toFloat(),
            y = screenY.toFloat(),
            downX = screenX.toFloat(),
            downY = screenY.toFloat(),
            downSeconds = elapsedSeconds,
            lastSeconds = elapsedSeconds,
        )
        pointers[pointer] = tracked
        longPressFired = false
        if (pointers.size == 1) {
            longPressPointer = tracked
        }
        if (pointers.size == 2) {
            beginPinch()
        }
        return false
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        val tracked = pointers[pointer] ?: return false
        val previousX = tracked.x
        val previousY = tracked.y
        val dt = (elapsedSeconds - tracked.lastSeconds).coerceAtLeast(1f / 120f)
        tracked.velocityX = (screenX - previousX) / dt
        tracked.velocityY = (screenY - previousY) / dt
        tracked.x = screenX.toFloat()
        tracked.y = screenY.toFloat()
        tracked.lastSeconds = elapsedSeconds
        val moved = distance(tracked.x, tracked.y, tracked.downX, tracked.downY)
        if (moved > tapSlop) {
            longPressPointer = null
        }
        if (isPinching && pointers.size >= 2) {
            val pair = pinchPair() ?: return false
            listener.pinch(pinchInitialFirst!!, pinchInitialSecond!!, pair.first, pair.second)
            listener.zoom(pinchInitialDistance, distance(pair.first.x, pair.first.y, pair.second.x, pair.second.y))
            return true
        }
        if (moved > tapSlop) {
            isPanning = true
            listener.pan(tracked.x, tracked.y, tracked.x - previousX, tracked.y - previousY)
            return true
        }
        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val tracked = pointers.remove(pointer) ?: return false
        tracked.x = screenX.toFloat()
        tracked.y = screenY.toFloat()
        var consumed = false
        if (isPinching) {
            isPinching = false
            pinchInitialFirst = null
            pinchInitialSecond = null
            listener.pinchStop()
            consumed = true
        } else if (isPanning) {
            isPanning = pointers.isNotEmpty()
            if (!isPanning) {
                listener.panStop(tracked.x, tracked.y)
                val speed = sqrt(tracked.velocityX * tracked.velocityX + tracked.velocityY * tracked.velocityY)
                if (speed >= flingThreshold) {
                    listener.fling(tracked.velocityX, tracked.velocityY)
                }
                consumed = true
            }
        } else if (!longPressFired) {
            val duration = elapsedSeconds - tracked.downSeconds
            val moved = distance(tracked.x, tracked.y, tracked.downX, tracked.downY)
            if (duration <= tapMaxSeconds && moved <= tapSlop) {
                if (elapsedSeconds - lastTapSeconds > tapMaxSeconds * 2f) tapCount = 0
                tapCount++
                lastTapSeconds = elapsedSeconds
                consumed = listener.tap(tracked.x, tracked.y, tapCount)
            }
        }
        if (pointers.isEmpty()) {
            longPressPointer = null
            longPressFired = false
        }
        return consumed
    }

    /** Starts a two-pointer pinch from the current tracked pointers. */
    private fun beginPinch() {
        val pair = pinchPair() ?: return
        isPinching = true
        isPanning = false
        longPressPointer = null
        pinchInitialFirst = pair.first
        pinchInitialSecond = pair.second
        pinchInitialDistance = distance(pair.first.x, pair.first.y, pair.second.x, pair.second.y)
    }

    /** Current first two pointers as [Pointer] samples. */
    private fun pinchPair(): Pair<Pointer, Pointer>? {
        if (pointers.size < 2) return null
        val values = pointers.values.toList()
        return Pointer(values[0].id, values[0].x, values[0].y, Pointer.Kind.Move) to
            Pointer(values[1].id, values[1].x, values[1].y, Pointer.Kind.Move)
    }

    /**
     * Euclidean distance between two points.
     *
     * @param x1 first X
     * @param y1 first Y
     * @param x2 second X
     * @param y2 second Y
     */
    private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val deltaX = x1 - x2
        val deltaY = y1 - y2
        return sqrt(deltaX * deltaX + deltaY * deltaY)
    }

    /**
     * Live pointer sample used while a gesture is in progress.
     *
     * @param id Android pointer id
     * @param x current X
     * @param y current Y
     * @param downX X at press
     * @param downY Y at press
     * @param downSeconds elapsed seconds at press
     * @param lastSeconds elapsed seconds at last sample
     * @param velocityX recent X speed in pixels per second
     * @param velocityY recent Y speed in pixels per second
     */
    private data class TrackedPointer(
        val id: Int,
        var x: Float,
        var y: Float,
        val downX: Float,
        val downY: Float,
        val downSeconds: Float,
        var lastSeconds: Float,
        var velocityX: Float = 0f,
        var velocityY: Float = 0f,
    )
}

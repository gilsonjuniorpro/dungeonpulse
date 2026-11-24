/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.pool

/**
 * Simple object pool. [factory] builds a new instance when the shelf is empty.
 *
 * Call [obtain] to take an instance and [recycle] when done. If [T] implements [Poolable],
 * [Poolable.reset] runs automatically on recycle. [Emitter] uses this for particles.
 *
 * Typical use:
 * ```
 * val shots = Pool(factory = { Shot() })
 * val shot = shots.obtain()
 * shots.recycle(shot)
 * ```
 *
 * @param factory creates a new object when none are idle
 * @param onObtain called after an instance is taken
 * @param onRecycle called before an instance is put back
 */
class Pool<T>(
    private val factory: () -> T,
    private val onObtain: (T) -> Unit = {},
    private val onRecycle: (T) -> Unit = {},
) {
    private val idle = ArrayDeque<T>()

    /** How many objects this pool has ever created. */
    var createdCount: Int = 0
        private set

    /** How many objects are waiting on the shelf. */
    val idleCount: Int get() = idle.size

    /** Takes an idle instance or creates a new one. */
    fun obtain(): T {
        val item = idle.removeFirstOrNull() ?: factory().also { createdCount++ }
        onObtain(item)
        return item
    }

    /**
     * Returns [item] to the shelf after [onRecycle].
     *
     * @param item instance to reuse later
     */
    fun recycle(item: T) {
        if (item is Poolable) item.reset()
        onRecycle(item)
        idle.addLast(item)
    }

    /**
     * Creates [count] idle instances up front.
     *
     * @param count how many to create
     */
    fun prefill(count: Int) {
        repeat(count) { idle.addLast(factory().also { createdCount++ }) }
    }

    /** Drops every idle instance. Live objects are not affected. */
    fun clear() {
        idle.clear()
    }
}

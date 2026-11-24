/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.asset

/**
 * Queue of background load jobs. Decode off the GL thread, then apply on the next [pump].
 *
 * Typical use:
 * ```
 * val queue = LoadQueue()
 * queue.submit("ships") { AndroidTextures(...).image("gfx/ships.png") }
 * // on GL / main:
 * queue.pump { key, atlas -> pulse.assets.put(key, atlas) }
 * ```
 */
class LoadQueue {
    private val pending = ArrayDeque<Job>()
    private val ready = ArrayDeque<Ready>()

    /** Jobs waiting to run. */
    val pendingCount: Int get() = pending.size

    /** Results waiting to be applied. */
    val readyCount: Int get() = ready.size

    /**
     * Enqueues work under [key].
     *
     * @param key asset name
     * @param load producer that may block
     */
    fun submit(key: String, load: () -> Any) {
        pending.addLast(Job(key, load))
    }

    /**
     * Runs at most [limit] pending jobs on the calling thread.
     *
     * @param limit max jobs this call
     */
    fun decode(limit: Int = 1) {
        repeat(limit.coerceAtLeast(0)) {
            val job = pending.removeFirstOrNull() ?: return
            ready.addLast(Ready(job.key, job.load()))
        }
    }

    /** Runs every pending job on the calling thread. */
    fun decodeAll() {
        decode(pendingCount)
    }

    /**
     * Applies ready results.
     *
     * @param onReady consumer
     */
    fun pump(onReady: (String, Any) -> Unit) {
        while (ready.isNotEmpty()) {
            val item = ready.removeFirst()
            onReady(item.key, item.value)
        }
    }

    private data class Job(val key: String, val load: () -> Any)

    private data class Ready(val key: String, val value: Any)
}

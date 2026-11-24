package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.asset.LoadQueue

/**
 * Staged asset loader built on Pulse [LoadQueue] so heavy decodes never stall the GL frame loop.
 */
class VaultAssetLoader(
    private val queue: LoadQueue = LoadQueue(),
) {
    private val loaded = LinkedHashMap<String, Any>()

    val pendingCount: Int get() = queue.pendingCount
    val readyCount: Int get() = queue.readyCount
    val loadedCount: Int get() = loaded.size

    fun enqueue(key: String, producer: () -> Any) {
        queue.submit(key, producer)
    }

    fun decodeStep(limit: Int = 1) {
        queue.decode(limit)
    }

    fun decodeAllAndPump(): Int {
        queue.decodeAll()
        var count = 0
        queue.pump { key, value ->
            loaded[key] = value
            count++
        }
        return count
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): T? = loaded[key] as? T
}
